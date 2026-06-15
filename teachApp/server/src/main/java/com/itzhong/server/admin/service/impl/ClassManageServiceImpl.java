package com.itzhong.server.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.model.dto.ClassInfoDto;
import com.itzhong.model.dto.ClassQuery;
import com.itzhong.model.entity.ClassInfo;
import com.itzhong.model.vo.ClassInfoVo;
import com.itzhong.server.admin.mapper.ClassManageMapper;
import com.itzhong.server.admin.service.ClassManageService;
import com.itzhong.server.common.mapper.ClassMapper;
import com.itzhong.server.common.service.ISubjectService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.itzhong.common.result.ResultCodeEnum.FILES_FORM_ERROR;
import static com.itzhong.common.result.ResultCodeEnum.SAVE_ERROR;

@Service
@RequiredArgsConstructor
public class ClassManageServiceImpl extends ServiceImpl<ClassManageMapper, ClassInfo> implements ClassManageService {

    private final VectorStore vectorStore;

    private final ClassManageMapper classManageMapper;

    private final TextSplitter textSplitter = new TokenTextSplitter();

    private final ClassMapper classInfoMapper;

    private final ISubjectService subjectService;
    @Override
    public void uploadClass(Long id, MultipartFile file) {
        if (Objects.equals(file.getContentType(), "application/vnd.openxmlformats-officedocument.wordprocessingml.document") || Objects.equals(file.getContentType(), "application/msword")) {
            writeDocxToVectorStore(file.getResource(),id);
        }
        else if (Objects.equals(file.getContentType(), "application/pdf")) {
            writePdfToVectorStore(file.getResource(),id);
        }
        else {
            throw new TeachException(FILES_FORM_ERROR);
        }

    }

    @Override
    public Long saveClass(ClassInfo classEntity) {
        classEntity.setPublisherId(LoginUserHolder.getLoginUser().getUserId());
        int result = classManageMapper.insert(classEntity);
        if (result == 0){
            throw new TeachException(SAVE_ERROR);
        }
        return classEntity.getId();
    }

    @Override
    public void updateClass(ClassInfoDto classInfoDto) {
        ClassInfo classInfo = BeanUtil.copyProperties(classInfoDto, ClassInfo.class);
        classInfoMapper.update(new LambdaUpdateWrapper<ClassInfo>()
                .eq( ClassInfo::getId,  classInfo.getId())
                .set(classInfo.getName() != null,ClassInfo::getName, classInfo.getName())
                .set(classInfo.getDescription() != null,ClassInfo::getDescription, classInfo.getDescription())
                .set(classInfo.getSubjectId() != null,ClassInfo::getSubjectId, classInfo.getSubjectId()));
    }

    @Override
    public List<ClassInfoVo> pageClass(ClassQuery classQuery) {
        Page<ClassInfo> page = new Page<>(classQuery.getCurrent(), classQuery.getSize());
        Page<ClassInfo> coursePage = this.page(page,
                new LambdaQueryWrapper<ClassInfo>()
                        .eq(classQuery.getSubjectId()!= null,ClassInfo::getSubjectId, classQuery.getSubjectId())
                        .like(classQuery.getName() != null,ClassInfo::getName, classQuery.getName()));

        List<ClassInfo> records = coursePage.getRecords();
        ArrayList<ClassInfoVo> classInfoVos = new ArrayList<>();

        for (ClassInfo record : records) {
            ClassInfoVo classInfoVo = new ClassInfoVo();
            classInfoVo.setId(record.getId());
            classInfoVo.setName(record.getName());
            classInfoVo.setDescription(record.getDescription());
            classInfoVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            classInfoVo.setDocUrl(record.getFileUrl());
            classInfoVos.add(classInfoVo);
        }
        return classInfoVos;

    }

    @Override
    public void removeResource(Long id) {
        removeById(id);
        vectorStore.delete("docId == '" + id + "'");
    }

    private void writePdfToVectorStore(Resource resource,Long id) {
        // 1.创建PDF的读取器
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                resource, // 文件源
                PdfDocumentReaderConfig.builder()
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .withPagesPerDocument(1) // 每1页PDF作为一个Document
                        .build()
        );
        // 2.读取PDF文档，拆分为Document
        List<Document> documents = reader.read();
        // 3.添加自定义 metadata（如 docId、filename 等）
        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            doc.getMetadata().put("docId", id.toString());
        }
        // 4.写入向量库
        vectorStore.add(documents);
    }

    private void writeDocxToVectorStore(Resource resource, Long id) {

        List<Document> documents = null;
        try {
            documents = readDoc(resource);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // 3.添加自定义 metadata（如 docId、filename 等）
        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            doc.getMetadata().put("docId", id.toString());
        }
        // 4.写入向量库
        for (Document document : documents) {
            vectorStore.add(Collections.singletonList(document));
        }
    }

    private List<Document> readDoc(InputStream is) throws Exception {
        try (XWPFDocument xdoc = new XWPFDocument(is)) {
            StringBuilder fullText = new StringBuilder();
            for (XWPFParagraph paragraph : xdoc.getParagraphs()) {
                fullText.append(paragraph.getText()).append("\n");
            }

            // 创建 Document，并添加 metadata
            Document doc = new Document(fullText.toString());

            // 返回 split 后的 chunks，每个 chunk 都会带有 metadata
            return textSplitter.split(doc);
        }
    }


    private List<Document> readDoc(Resource resource) throws Exception {
        try (InputStream is = resource.getInputStream()) {
            return readDoc(is);
        }
    }
}
