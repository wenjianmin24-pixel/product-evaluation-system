package com.example.evaluation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.evaluation.entity.Evaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EvaluationMapper extends BaseMapper<Evaluation> {

    @Select("SELECT star_score FROM product_evaluation WHERE product_id = #{productId} AND status = 1 AND is_deleted = 0")
    List<Integer> selectStarScoresByProductId(Long productId);
}
