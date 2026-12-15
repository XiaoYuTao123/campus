package com.compus.compusplatform.module8_club.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module8_club.entity.Activity;
import com.compus.compusplatform.module8_club.entity.Club;

public interface ClubService {
    Object listMyClubs(Long uid);

    PageResult<Club> listClubs(int p, String k);

    Club applyCreateClub(Long uid, Club c);

    void approveClub(Long id);

    void rejectClub(Long id);

    void applyJoin(Long uid, Long id);

    void leaveClub(Long uid, Long id);

    void updateClubDesc(Long uid, Long id, String description, String logo, boolean admin);

    PageResult<Activity> listActivities(Long id, int p);

    Activity createActivity(Long uid, Long id, Activity a, boolean admin);

    void updateActivity(Long uid, Long id, Long actId, Activity a, boolean admin);

    void cancelActivity(Long uid, Long id, Long actId, boolean admin);

    void signup(Long uid, Long id);

    void checkIn(Long uid, Long id, String code);

    Object listCheckins(Long id, Long uid, boolean admin);

    Object myActivities(Long uid);

    Object addPost(Long uid, Long id, String content, boolean admin);

    Object listApplications(Long id, Long uid, boolean admin);

    void approveApplication(Long uid, Long id, boolean admin);

    void rejectApplication(Long uid, Long id, boolean admin);

    Club getClubDetail(Long id);

    Object listPendingClubs();

    Object listPosts(Long id);

    Object listMembers(Long id);

    void deleteClub(Long uid, Long id, boolean isSystemAdmin);

    Object listMyMemberships(Long uid);
}
