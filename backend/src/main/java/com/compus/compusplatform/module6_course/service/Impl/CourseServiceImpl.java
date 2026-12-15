package com.compus.compusplatform.module6_course.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module6_course.dao.CourseDAO;
import com.compus.compusplatform.module6_course.dao.ReviewDAO;
import com.compus.compusplatform.module6_course.dao.ReviewVoteDAO;
import com.compus.compusplatform.module6_course.entity.Course;
import com.compus.compusplatform.module6_course.entity.CourseReview;
import com.compus.compusplatform.module6_course.entity.ReviewVote;
import com.compus.compusplatform.module6_course.service.CourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseDAO courseDAO;
    private final ReviewDAO reviewDAO;
    private final ReviewVoteDAO voteDAO;

    public CourseServiceImpl(CourseDAO c, ReviewDAO r, ReviewVoteDAO v) {
        this.courseDAO = c;
        this.reviewDAO = r;
        this.voteDAO = v;
    }

    @Override
    public PageResult<Course> searchCourses(int page, String keyword) {
        var qw = new LambdaQueryWrapper<Course>();
        if (keyword != null && !keyword.isEmpty())
            qw.and(w -> w.like(Course::getName, keyword).or().like(Course::getTeacher, keyword));
        var p = courseDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(Course::getAvgRating));
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public Course getCourseDetail(Long id) {
        return courseDAO.selectById(id);
    }

    @Override
    public PageResult<CourseReview> listReviews(Long courseId, int page) {
        var qw = new LambdaQueryWrapper<CourseReview>().eq(CourseReview::getCourseId, courseId).eq(CourseReview::getStatus, "approved");
        var p = reviewDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(CourseReview::getCreateTime));
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    @Transactional
    public CourseReview addReview(Long userId, Long courseId, Integer rating, String content) {
        CourseReview r = new CourseReview();
        r.setCourseId(courseId);
        r.setUserId(userId);
        r.setRating(rating);
        r.setContent(content);
        r.setLikeCount(0);
        r.setDislikeCount(0);
        r.setStatus("approved");
        r.setCreateTime(LocalDateTime.now());
        reviewDAO.insert(r);
        //  更新ReviewCount
        Course c = courseDAO.selectById(courseId);
        if (c.getReviewCount() == null) c.setReviewCount(0);
        long cnt = c.getReviewCount() + 1;
        //  跟新平均分
        double avg = (c.getAvgRating() == null ? 0 : c.getAvgRating() * c.getReviewCount() + rating) / cnt;
        c.setAvgRating(Math.round(avg * 10.0) / 10.0);
        c.setReviewCount((int) cnt);
        courseDAO.updateById(c);
        return r;
    }

    @Override
    public void likeReview(Long userId, Long reviewId) {
        if (voteDAO.selectOne(new LambdaQueryWrapper<ReviewVote>().eq(ReviewVote::getUserId, userId).eq(ReviewVote::getReviewId, reviewId)) != null)
            throw new RuntimeException("已评价过");
        CourseReview r = reviewDAO.selectById(reviewId);
        r.setLikeCount(r.getLikeCount() + 1);
        reviewDAO.updateById(r);
        ReviewVote v = new ReviewVote();
        v.setUserId(userId);
        v.setReviewId(reviewId);
        v.setType("like");
        v.setCreateTime(LocalDateTime.now());
        voteDAO.insert(v);
    }

    @Override
    public void dislikeReview(Long userId, Long reviewId) {
        if (voteDAO.selectOne(new LambdaQueryWrapper<ReviewVote>().eq(ReviewVote::getUserId, userId).eq(ReviewVote::getReviewId, reviewId)) != null)
            throw new RuntimeException("已评价过");
        CourseReview r = reviewDAO.selectById(reviewId);
        r.setDislikeCount(r.getDislikeCount() + 1);
        reviewDAO.updateById(r);
        ReviewVote v = new ReviewVote();
        v.setUserId(userId);
        v.setReviewId(reviewId);
        v.setType("dislike");
        v.setCreateTime(LocalDateTime.now());
        voteDAO.insert(v);
    }
}

