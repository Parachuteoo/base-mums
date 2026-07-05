package com.base.mums.guide.infrastructure.persistence.converter;

import com.base.mums.guide.domain.review.GuideReview;
import com.base.mums.guide.infrastructure.persistence.po.GuideReviewPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideReviewConverter {

    GuideReviewConverter INSTANCE = Mappers.getMapper(GuideReviewConverter.class);

    GuideReview toDomain(GuideReviewPO po);

    GuideReviewPO toPO(GuideReview domain);

    List<GuideReview> toDomainList(List<GuideReviewPO> poList);

    List<GuideReviewPO> toPOList(List<GuideReview> domainList);
}
