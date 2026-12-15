package com.compus.compusplatform.module9_admin.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module1_user.entity.User;
import com.compus.compusplatform.module6_course.entity.CourseReview;
import com.compus.compusplatform.module9_admin.entity.Announcement;

public interface AdminService {
    PageResult<User> listUsers(int page, String keyword);

    void toggleUserStatus(Long id);

    PageResult<CourseReview> listPendingReviews(int page);

    void approveReview(Long id);

    void rejectReview(Long id, String orDefault);

    PageResult<Announcement> listAnnouncements(int page);

    Announcement publishAnnouncement(Long adminId, Announcement ann);

    void updateAnnouncement(Long id, Announcement ann);

    void deleteAnnouncement(Long id);

    Object getStatistics();
}
