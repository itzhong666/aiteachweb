package com.itzhong.server.teacher.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.common.utils.AliOssUtil;
import com.itzhong.model.dto.CourseQuery;
import com.itzhong.model.entity.CourseLessonPlan;
import com.itzhong.model.vo.CourseLessonPlanVo;
import com.itzhong.model.vo.CourseManageVo;
import com.itzhong.model.vo.CourseVo;
import com.itzhong.server.admin.mapper.ClassManageMapper;
import com.itzhong.server.common.service.ISubjectService;
import com.itzhong.server.common.service.IUserService;
import com.itzhong.server.teacher.mapper.CourseLessonMapper;
import com.itzhong.server.teacher.service.CourseLessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.constant.RedisConstant.GENERATE_COURSE_PREFIX;

@Service
@RequiredArgsConstructor
public class CourseLessonServiceImpl extends ServiceImpl<CourseLessonMapper, CourseLessonPlan> implements CourseLessonService {

    private final ISubjectService subjectService;

    private final ClassManageMapper classManageMapper;

    private final StringRedisTemplate redisTemplate;

    private final IUserService userService;

    @Override
    public List<CourseVo> pageCourse(CourseQuery courseQuery) {
        Page<CourseLessonPlan> page = new Page<>(courseQuery.getCurrent(), courseQuery.getSize());
        Page<CourseLessonPlan> coursePage =page(page,
                new LambdaQueryWrapper<CourseLessonPlan>()
                        .eq(courseQuery.getSubjectId()!= null,CourseLessonPlan::getSubjectId, courseQuery.getSubjectId()));

        List<CourseLessonPlan> records = coursePage.getRecords();
        ArrayList<CourseVo> courseVos = new ArrayList<>();
        for (CourseLessonPlan record : records) {
            CourseVo courseVo = new CourseVo();
            courseVo.setId(record.getId());
            if (record.getSubjectId() != null) courseVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            if (record.getDocumentId() != null) courseVo.setDocumentName(classManageMapper.selectById(record.getDocumentId()).getName());
            if (record.getId() != null) courseVo.setId(record.getId());
            courseVo.setName(record.getName());
            courseVos.add(courseVo);
        }
        return courseVos;
    }

    @Override
    public CourseLessonPlanVo detailCourse(Long id) {
        String key = GENERATE_COURSE_PREFIX + id + ":" + LoginUserHolder.getLoginUser().getUserId();
        CourseLessonPlan courseLessonPlan = this.getById(id);
        if (!StringUtils.hasText(courseLessonPlan.getTeachingGoals())){
            if (redisTemplate.hasKey(key)){
                throw new TeachException(ResultCodeEnum.GENERATE_COURSE_STATUS1);
            }
            throw new TeachException(ResultCodeEnum.GENERATE_COURSE_STATUS2);
        }
        CourseLessonPlanVo courseLessonPlanVo = BeanUtil.copyProperties(courseLessonPlan, CourseLessonPlanVo.class);
        if (courseLessonPlan.getDocumentId() != null) courseLessonPlanVo.setDocumentName(classManageMapper.selectById(courseLessonPlan.getDocumentId()).getName());
        if (courseLessonPlan.getSubjectId() != null) courseLessonPlanVo.setSubjectName(subjectService.getById(courseLessonPlan.getSubjectId()).getSubjectName());
        return courseLessonPlanVo;
    }

    @Override
    public List<CourseManageVo> adminPageCourse(CourseQuery courseQuery) {
        Page<CourseLessonPlan> courseLessonPlanPage = new Page<>(courseQuery.getCurrent(), courseQuery.getSize());
        Page<CourseLessonPlan> coursePage = page(courseLessonPlanPage,
                new LambdaQueryWrapper<CourseLessonPlan>()
                        .eq(courseQuery.getSubjectId() != null, CourseLessonPlan::getSubjectId, courseQuery.getSubjectId()));
        List<CourseLessonPlan> records = coursePage.getRecords();
        ArrayList<CourseManageVo> courseManageVos = new ArrayList<>();
        for (CourseLessonPlan record : records) {
            CourseManageVo courseManageVo = BeanUtil.copyProperties(record, CourseManageVo.class);
            if (record.getSubjectId() != null) courseManageVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            if (record.getDocumentId() != null) courseManageVo.setDocumentName(classManageMapper.selectById(record.getDocumentId()).getName());
            courseManageVo.setPublisherName(userService.getById(record.getUserId()).getRealName());
            courseManageVos.add(courseManageVo);
        }
        return courseManageVos;
    }

    @Override
    public String exportCourse(CourseQuery courseQuery) {

        List<CourseManageVo> courseManageVos = adminPageCourse(courseQuery);
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        String objectName = "exports/course_data_" + System.currentTimeMillis() + "_" + userId + ".xlsx";
        // 使用 ByteArrayOutputStream 来捕获生成的 Excel 文件
        ByteArrayOutputStream outputStream  = new ByteArrayOutputStream();
        EasyExcel.write(outputStream , CourseManageVo.class).sheet("课件信息").doWrite(courseManageVos);

        // 3. 转换为 InputStream 以便上传
        ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());

        // 4. 上传到阿里云 OSS
        String downloadUrl = AliOssUtil.uploadFile(objectName, inputStream);

        // 5. 返回下载链接
        return downloadUrl;
    }
}
