package com.base.mums.guide.app.assembler;

import com.base.mums.guide.app.dto.GuideReviewCreateCommand;
import com.base.mums.guide.app.dto.GuideReviewDTO;
import com.base.mums.guide.domain.review.GuideReview;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GuideReviewAssembler {

    GuideReview toDomain(GuideReviewCreateCommand cmd);

    GuideReviewDTO toDTO(GuideReview review);

    List<GuideReviewDTO> toDTOList(List<GuideReview> reviews);
}
