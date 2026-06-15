package com.itzhong.server.teacher.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.dto.GeneratePptDto;
import com.itzhong.model.dto.PptDto;
import com.itzhong.model.entity.PptInfo;
import com.itzhong.model.vo.PptInfoVo;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-07-12
 */
public interface IPptInfoService extends IService<PptInfo> {

    Flux<String> pptDocument(Long courseId,String  need);

    String generatePPT(GeneratePptDto generatePptDto);

    void savePPT(PptDto pptDto);

    List<PptInfoVo> getPPTList(Integer pageNum, Integer pageSize, Long subjectId, String name);
}
