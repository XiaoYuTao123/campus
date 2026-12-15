package com.compus.compusplatform.module9_admin.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module1_user.entity.User;
import com.compus.compusplatform.module6_course.dao.ReviewDAO;
import com.compus.compusplatform.module6_course.entity.CourseReview;
import com.compus.compusplatform.module9_admin.dao.AnnouncementDAO;
import com.compus.compusplatform.module9_admin.entity.Announcement;
import com.compus.compusplatform.module9_admin.service.AdminService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserDAO userDAO;
    private final ReviewDAO reviewDAO;
    private final AnnouncementDAO announcementDAO;

    public AdminServiceImpl(UserDAO userDAO, ReviewDAO reviewDAO, AnnouncementDAO announcementDAO) {
        this.userDAO = userDAO;
        this.reviewDAO = reviewDAO;
        this.announcementDAO = announcementDAO;
    }

    @Override
    public PageResult<User> listUsers(int page, String keyword) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            qw.and(w -> w.like(User::getAccount, keyword).or().like(User::getNickname, keyword));
        qw.orderByDesc(User::getCreateTime);
        Page<User> p = userDAO.selectPage(new Page<>(page, 10), qw);
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public void toggleUserStatus(Long userId) {
        User user = userDAO.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userDAO.updateById(user);
    }

    @Override
    public PageResult<CourseReview> listPendingReviews(int page) {
        LambdaQueryWrapper<CourseReview> qw = new LambdaQueryWrapper<>();
        qw.eq(CourseReview::getStatus, "pending").orderByDesc(CourseReview::getCreateTime);
        Page<CourseReview> p = reviewDAO.selectPage(new Page<>(page, 10), qw);
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public void approveReview(Long reviewId) {
        CourseReview r = reviewDAO.selectById(reviewId);
        r.setStatus("approved");
        reviewDAO.updateById(r);
    }

    @Override
    public void rejectReview(Long reviewId, String reason) {
        CourseReview r = reviewDAO.selectById(reviewId);
        r.setStatus("rejected");
        r.setContent(r.getContent() + " [拒绝原因: " + reason + "]");
        reviewDAO.updateById(r);
    }

    @Override

    public PageResult<Announcement> listAnnouncements(int page) {
        LambdaQueryWrapper<Announcement> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(Announcement::getPriority).orderByDesc(Announcement::getCreateTime);
        Page<Announcement> p = announcementDAO.selectPage(new Page<>(page, 10), qw);
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public Announcement publishAnnouncement(Long adminId, Announcement ann) {
        ann.setPublisherId(adminId);
        ann.setStatus("published");
        ann.setViewCount(0);
        ann.setCreateTime(LocalDateTime.now());
        announcementDAO.insert(ann);
        return ann;
    }

    @Override
    public void updateAnnouncement(Long id, Announcement ann) {
        ann.setId(id);
        ann.setUpdateTime(LocalDateTime.now());
        announcementDAO.updateById(ann);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        announcementDAO.deleteById(id);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userDAO.selectCount(null));
        stats.put("announcementCount", announcementDAO.selectCount(null));
        return stats;
    }
}

