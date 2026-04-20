package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Review;
import com.gk.erandrunning.mapper.ReviewMapper;
import com.gk.erandrunning.service.ReviewService;
import org.springframework.stereotype.Service;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {
}
