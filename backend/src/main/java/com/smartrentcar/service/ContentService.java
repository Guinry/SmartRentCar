package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.ContentArticle;
import com.smartrentcar.domain.entity.Faq;
import com.smartrentcar.domain.entity.ServiceProduct;
import com.smartrentcar.dto.content.ArticleCreateRequest;
import com.smartrentcar.dto.content.FaqCreateRequest;
import com.smartrentcar.mapper.ContentArticleMapper;
import com.smartrentcar.mapper.FaqMapper;
import com.smartrentcar.mapper.ServiceProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContentService {
    private final ContentArticleMapper articleMapper;
    private final FaqMapper faqMapper;
    private final ServiceProductMapper serviceProductMapper;

    public List<ContentArticle> articles() {
        return Sorts.desc(articleMapper.selectList(null), ContentArticle::getId);
    }

    public ContentArticle createArticle(ArticleCreateRequest request) {
        ContentArticle article = new ContentArticle();
        article.setTitle(request.getTitle());
        article.setCategory(request.getCategory());
        article.setSummary(request.getSummary());
        article.setCoverUrl(request.getCoverUrl());
        article.setStatus(Statuses.ACTIVE);
        article.setPublishedAt(LocalDateTime.now());
        articleMapper.insert(article);
        return article;
    }

    public List<Faq> faqs() {
        return Sorts.asc(faqMapper.selectList(null), Faq::getSortOrder);
    }

    public Faq createFaq(FaqCreateRequest request) {
        Faq faq = new Faq();
        faq.setQuestion(request.getQuestion());
        faq.setAnswer(request.getAnswer());
        faq.setCategory(request.getCategory());
        faq.setSortOrder(request.getSortOrder());
        faq.setStatus(Statuses.ACTIVE);
        faqMapper.insert(faq);
        return faq;
    }

    public List<ServiceProduct> serviceProducts() {
        return Sorts.asc(serviceProductMapper.selectList(null), ServiceProduct::getSortOrder);
    }
}
