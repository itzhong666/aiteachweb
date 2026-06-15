package com.itzhong.server.teacher.service.impl;

import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.GeneratePptDto;
import com.itzhong.model.dto.PptDto;
import com.itzhong.model.entity.PptInfo;
import com.itzhong.model.vo.PptInfoVo;
import com.itzhong.server.common.mapper.SubjectMapper;
import com.itzhong.server.teacher.mapper.CourseLessonMapper;
import com.itzhong.server.teacher.mapper.PptInfoMapper;
import com.itzhong.server.teacher.service.IPptInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.constant.SystemConstants.PPT_SYSTEM_PROMPT;
import static com.itzhong.common.constant.SystemConstants.SAVE_PPT_SYSTEM_PROMPT;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-07-12
 */
@Service
@RequiredArgsConstructor
public class PptInfoServiceImpl extends ServiceImpl<PptInfoMapper, PptInfo> implements IPptInfoService {

    private final CourseLessonMapper courseLessonMapper;

    private final VectorStore vectorStore;

    private final ChatClient chatClient;

    private final SubjectMapper subjectMapper;

    @Override
    public Flux<String> pptDocument(Long courseId,String need) {
        String documentId = courseLessonMapper.selectById(courseId).getDocumentId();

        SearchRequest request = SearchRequest.builder()
                .query("我需要课程的基本信息，以便生成ppt大纲")
                .topK(15)
                .similarityThreshold(0.6)
                .filterExpression("docId == '" + documentId + "'")
                .build();

        QuestionAnswerAdvisor build = QuestionAnswerAdvisor.builder(vectorStore).searchRequest(request).build();

        try {
            return chatClient.prompt()
                    .system(PPT_SYSTEM_PROMPT)
                    .advisors(build)
                    .user("用户的需求是：" + need)
                    .stream()
                    .content();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String generatePPT(GeneratePptDto generatePptDto) {

        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey("sk-79b66f6712744c5da21789089373eee5")
                .appId("f91ac74b316c475cbc810fd1c4ba800b")
                .prompt("ppt大纲：" + generatePptDto.getDocument() + "\n\n" + "用户需求：" + generatePptDto.getNeed())
                .build();

        Application application = new Application();
        ApplicationResult result = null;
        try {
            result = application.call(param);
        } catch (NoApiKeyException e) {
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        } catch (InputRequiredException e) {
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
        return result.getOutput().getText();

    }

    @Override
    public void savePPT(PptDto pptDto) {

        String url = chatClient.prompt()
                .system(SAVE_PPT_SYSTEM_PROMPT)
                .user(pptDto.getPptUrl())
                .call()
                .content();

        PptInfo pptInfo = new PptInfo();
        pptInfo.setCourseId(pptDto.getCourseId());
        pptInfo.setUserId(LoginUserHolder.getLoginUser().getUserId());
        pptInfo.setDocumentId(courseLessonMapper.selectById(pptDto.getCourseId()).getDocumentId());
        pptInfo.setPptUrl(url);
        pptInfo.setName(pptDto.getName());
        save(pptInfo);
    }

    @Override
    public List<PptInfoVo> getPPTList(Integer pageNum, Integer pageSize, Long subjectId, String name) {
        Page<PptInfo> pptInfoPage = new Page<>(pageNum, pageSize);
        Page<PptInfo> page = page(pptInfoPage, new LambdaQueryWrapper<PptInfo>()
                .like(StringUtils.hasText(name), PptInfo::getName, name)
                .eq(PptInfo::getUserId, LoginUserHolder.getLoginUser().getUserId()));
        List<PptInfo> records = page.getRecords();
        ArrayList<PptInfoVo> pptInfoVos = new ArrayList<>();
        if (subjectId == null){
            for (PptInfo record : records) {
                    PptInfoVo pptInfoVo = new PptInfoVo();
                    pptInfoVo.setId(record.getId());
                    pptInfoVo.setName(record.getName());
                    pptInfoVo.setCourseName(courseLessonMapper.selectById(record.getCourseId()).getName());
                    pptInfoVo.setSubjectName(subjectMapper.selectById(courseLessonMapper.selectById(record.getCourseId()).getSubjectId()).getSubjectName());
                    pptInfoVo.setPptUrl(record.getPptUrl());
                    pptInfoVo.setCreatedAt(record.getCreatedAt());
                    pptInfoVos.add(pptInfoVo);
            }
            return pptInfoVos;
        }
        for (PptInfo record : records) {
            if (courseLessonMapper.selectById(record.getCourseId()).getSubjectId() == subjectId){
                PptInfoVo pptInfoVo = new PptInfoVo();
                pptInfoVo.setId(record.getId());
                pptInfoVo.setName(record.getName());
                pptInfoVo.setCourseName(courseLessonMapper.selectById(record.getCourseId()).getName());
                pptInfoVo.setSubjectName(subjectMapper.selectById(courseLessonMapper.selectById(record.getCourseId()).getSubjectId()).getSubjectName());
                pptInfoVo.setPptUrl(record.getPptUrl());
                pptInfoVo.setCreatedAt(record.getCreatedAt());
                pptInfoVos.add(pptInfoVo);
            }
        }
        return pptInfoVos;
    }
}
