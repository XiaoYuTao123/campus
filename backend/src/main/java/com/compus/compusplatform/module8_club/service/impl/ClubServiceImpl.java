package com.compus.compusplatform.module8_club.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module8_club.dao.*;
import com.compus.compusplatform.module8_club.entity.*;
import com.compus.compusplatform.module8_club.service.ClubService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class ClubServiceImpl implements ClubService {
    private final ClubDAO clubDAO;
    private final ClubMemberDAO memberDAO;
    private final ActivityDAO activityDAO;
    private final SignupDAO signupDAO;
    private final ClubPostDAO postDAO;

    public ClubServiceImpl(ClubDAO c, ClubMemberDAO m, ActivityDAO a, SignupDAO s, ClubPostDAO p) {
        this.clubDAO = c;
        this.memberDAO = m;
        this.activityDAO = a;
        this.signupDAO = s;
        this.postDAO = p;
    }

    @Override
    public List<ClubMember> listMyMemberships(Long userId) {
        return memberDAO.selectList(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getUserId, userId).in(ClubMember::getStatus, List.of("pending", "approved")).orderByDesc(ClubMember::getApplyTime));
    }

    @Override
    public List<Club> listMyClubs(Long userId) {
        List<ClubMember> memberships = memberDAO.selectList(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getUserId, userId).eq(ClubMember::getStatus, "approved"));
        if (memberships.isEmpty()) return List.of();
        List<Long> clubIds = memberships.stream().map(ClubMember::getClubId).toList();
        return clubDAO.selectBatchIds(clubIds);
    }
    
    @Override
    public PageResult<Club> listClubs(int page, String keyword) {
        var qw = new LambdaQueryWrapper<Club>().eq(Club::getStatus, "active");
        if (keyword != null && !keyword.isEmpty()) qw.like(Club::getName, keyword);
        var p = clubDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(Club::getMemberCount));
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public Club getClubDetail(Long id) {
        return clubDAO.selectById(id);
    }

    //创建社团(仅club_admin可申请,admin审批)
    @Override
    @Transactional
    public Club applyCreateClub(Long userId, Club club) {
        club.setAdminId(userId);
        club.setMemberCount(0);
        club.setStatus("pending");
        club.setCreateTime(LocalDateTime.now());
        clubDAO.insert(club);
        return club;
    }

    @Override
    public List<Club> listPendingClubs() {
        return clubDAO.selectList(new LambdaQueryWrapper<Club>().eq(Club::getStatus, "pending").orderByAsc(Club::getCreateTime));
    }

    @Override
    @Transactional
    public void approveClub(Long clubId) {
        Club club = clubDAO.selectById(clubId);
        if (club == null || !"pending".equals(club.getStatus())) throw new RuntimeException("申请不存在");
        club.setStatus("active");
        club.setMemberCount(1);
        clubDAO.updateById(club);
        ClubMember m = new ClubMember();
        m.setClubId(clubId);
        m.setUserId(club.getAdminId());
        m.setRole("admin");
        m.setStatus("approved");
        m.setApplyTime(LocalDateTime.now());
        m.setApproveTime(LocalDateTime.now());
        memberDAO.insert(m);
    }

    @Override
    @Transactional
    public void rejectClub(Long clubId) {
        Club club = clubDAO.selectById(clubId);
        if (club == null || !"pending".equals(club.getStatus())) throw new RuntimeException("申请不存在");
        club.setStatus("rejected");
        clubDAO.updateById(club);
    }

    @Override
    @Transactional
    public void deleteClub(Long userId, Long clubId, boolean isSystemAdmin) {
        Club club = clubDAO.selectById(clubId);
        if (club == null) throw new RuntimeException("社团不存在");
        if (!isSystemAdmin && !club.getAdminId().equals(userId)) throw new RuntimeException("仅系统管理员或社团创建者可解散");
        memberDAO.delete(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getClubId, clubId));
        activityDAO.delete(new LambdaQueryWrapper<Activity>().eq(Activity::getClubId, clubId));
        postDAO.delete(new LambdaQueryWrapper<ClubPost>().eq(ClubPost::getClubId, clubId));
        clubDAO.deleteById(clubId);
    }

    // 加入/退出
    @Override
    public void applyJoin(Long userId, Long clubId) {
        if (memberDAO.selectOne(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getClubId, clubId).eq(ClubMember::getUserId, userId)) != null)
            throw new RuntimeException("已申请或已加入");
        ClubMember m = new ClubMember();
        m.setClubId(clubId);
        m.setUserId(userId);
        m.setRole("member");
        m.setStatus("pending");
        m.setApplyTime(LocalDateTime.now());
        memberDAO.insert(m);
    }

    @Override
    @Transactional
    public void leaveClub(Long userId, Long clubId) {
        Club club = clubDAO.selectById(clubId);
        if (club == null) throw new RuntimeException("社团不存在");
        if (club.getAdminId().equals(userId)) throw new RuntimeException("社团管理员不可退出");
        ClubMember m = memberDAO.selectOne(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getClubId, clubId).eq(ClubMember::getUserId, userId));
        if (m == null) throw new RuntimeException("未加入该社团");
        memberDAO.deleteById(m.getId());
        club.setMemberCount(Math.max(0, club.getMemberCount() - 1));
        clubDAO.updateById(club);
    }

    @Override
    public PageResult<Activity> listActivities(Long clubId, int page) {
        var qw = new LambdaQueryWrapper<Activity>().eq(Activity::getClubId, clubId).in(Activity::getStatus, List.of("active", "cancelled"));
        var p = activityDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(Activity::getStartTime));
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    @Transactional
    public Activity createActivity(Long adminId, Long clubId, Activity a, boolean isSystemAdmin) {
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(clubId);
            if (club == null || !club.getAdminId().equals(adminId))
                throw new RuntimeException("无权限，仅社团管理员可操作");
        }
        a.setClubId(clubId);
        a.setSignupCount(0);
        a.setStatus("active");
        if (a.getCheckinCode() == null || a.getCheckinCode().isEmpty())
            a.setCheckinCode(String.format("%06d", new Random().nextInt(999999)));
        activityDAO.insert(a);
        return a;
    }

    @Override
    @Transactional
    public void updateActivity(Long adminId, Long clubId, Long activityId, Activity updated, boolean isSystemAdmin) {
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(clubId);
            if (club == null || !club.getAdminId().equals(adminId))
                throw new RuntimeException("无权限，仅社团管理员可操作");
        }
        Activity a = activityDAO.selectById(activityId);
        if (a == null || !a.getClubId().equals(clubId)) throw new RuntimeException("活动不存在");
        if (!"active".equals(a.getStatus())) throw new RuntimeException("仅可编辑进行中的活动");
        if (updated.getTitle() != null) a.setTitle(updated.getTitle());
        if (updated.getDescription() != null) a.setDescription(updated.getDescription());
        if (updated.getLocation() != null) a.setLocation(updated.getLocation());
        if (updated.getStartTime() != null) a.setStartTime(updated.getStartTime());
        if (updated.getEndTime() != null) a.setEndTime(updated.getEndTime());
        activityDAO.updateById(a);
    }

    @Override
    @Transactional
    public void cancelActivity(Long adminId, Long clubId, Long activityId, boolean isSystemAdmin) {
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(clubId);
            if (club == null || !club.getAdminId().equals(adminId))
                throw new RuntimeException("无权限，仅社团管理员可操作");
        }
        Activity a = activityDAO.selectById(activityId);
        if (a == null || !a.getClubId().equals(clubId)) throw new RuntimeException("活动不存在");
        a.setStatus("cancelled");
        activityDAO.updateById(a);
    }

    @Override
    public void signup(Long userId, Long activityId) {
        Activity a = activityDAO.selectById(activityId);
        if (a == null || !"active".equals(a.getStatus())) throw new RuntimeException("活动不存在或已取消");
        // 必须是该社团的已批准成员
        if (memberDAO.selectOne(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getClubId, a.getClubId()).eq(ClubMember::getUserId, userId).eq(ClubMember::getStatus, "approved")) == null)
            throw new RuntimeException("请先加入社团");
        if (a.getMaxParticipants() != null && a.getSignupCount() >= a.getMaxParticipants())
            throw new RuntimeException("名额已满");
        if (signupDAO.selectOne(new LambdaQueryWrapper<ActivitySignup>().eq(ActivitySignup::getActivityId, activityId).eq(ActivitySignup::getUserId, userId)) != null)
            throw new RuntimeException("已报名");
        ActivitySignup s = new ActivitySignup();
        s.setActivityId(activityId);
        s.setUserId(userId);
        s.setStatus("signed_up");
        s.setSignupTime(LocalDateTime.now());
        signupDAO.insert(s);
        a.setSignupCount(a.getSignupCount() + 1);
        activityDAO.updateById(a);
    }

    @Override
    public void checkIn(Long userId, Long activityId, String code) {
        Activity a = activityDAO.selectById(activityId);
        if (!code.equals(a.getCheckinCode())) throw new RuntimeException("签到码错误");
        ActivitySignup s = signupDAO.selectOne(new LambdaQueryWrapper<ActivitySignup>().eq(ActivitySignup::getActivityId, activityId).eq(ActivitySignup::getUserId, userId));
        if (s == null) throw new RuntimeException("未报名");
        if ("checked_in".equals(s.getStatus())) throw new RuntimeException("已签到，不可重复签到");
        s.setStatus("checked_in");
        s.setCheckinTime(LocalDateTime.now());
        signupDAO.updateById(s);
    }

    @Override
    public List<ActivitySignup> listCheckins(Long activityId, Long adminId, boolean isSystemAdmin) {
        Activity a = activityDAO.selectById(activityId);
        if (a == null) throw new RuntimeException("活动不存在");
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(a.getClubId());
            if (club == null || !club.getAdminId().equals(adminId))
                throw new RuntimeException("仅社团管理员可查看签到记录");
        }
        return signupDAO.selectList(new LambdaQueryWrapper<ActivitySignup>().eq(ActivitySignup::getActivityId, activityId).eq(ActivitySignup::getStatus, "checked_in").orderByAsc(ActivitySignup::getCheckinTime));
    }

    @Override

    public List<ActivitySignup> myActivities(Long userId) {
        return signupDAO.selectList(new LambdaQueryWrapper<ActivitySignup>().eq(ActivitySignup::getUserId, userId).orderByDesc(ActivitySignup::getSignupTime));
    }

    @Override
    public ClubPost addPost(Long userId, Long clubId, String content, boolean isSystemAdmin) {
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(clubId);
            if (club == null || !club.getAdminId().equals(userId)) throw new RuntimeException("仅社团管理员可发布动态");
        }
        ClubPost p = new ClubPost();
        p.setClubId(clubId);
        p.setUserId(userId);
        p.setContent(content);
        p.setCreateTime(LocalDateTime.now());
        postDAO.insert(p);
        return p;
    }

    @Override
    public List<ClubPost> listPosts(Long clubId) {
        return postDAO.selectList(new LambdaQueryWrapper<ClubPost>().eq(ClubPost::getClubId, clubId).orderByDesc(ClubPost::getCreateTime));
    }
    
    @Override
    public List<ClubMember> listMembers(Long clubId) {
        return memberDAO.selectList(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getClubId, clubId).eq(ClubMember::getStatus, "approved"));
    }

    @Override
    public List<ClubMember> listApplications(Long clubId, Long adminId, boolean isSystemAdmin) {
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(clubId);
            if (club == null || !club.getAdminId().equals(adminId)) throw new RuntimeException("仅社团管理员可查看");
        }
        return memberDAO.selectList(new LambdaQueryWrapper<ClubMember>().eq(ClubMember::getClubId, clubId).eq(ClubMember::getStatus, "pending").orderByDesc(ClubMember::getApplyTime));
    }

    @Override
    @Transactional
    public void approveApplication(Long adminId, Long memberId, boolean isSystemAdmin) {
        ClubMember m = memberDAO.selectById(memberId);
        if (m == null || !"pending".equals(m.getStatus())) throw new RuntimeException("申请不存在");
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(m.getClubId());
            if (club == null || !club.getAdminId().equals(adminId)) throw new RuntimeException("无权限");
        }
        Club club = clubDAO.selectById(m.getClubId());
        m.setStatus("approved");
        m.setApproveTime(LocalDateTime.now());
        memberDAO.updateById(m);
        club.setMemberCount(club.getMemberCount() + 1);
        clubDAO.updateById(club);
    }

    @Override
    public void updateClubDesc(Long adminId, Long clubId, String description, String logo, boolean isSystemAdmin) {
        Club club = clubDAO.selectById(clubId);
        if (!isSystemAdmin && (club == null || !club.getAdminId().equals(adminId)))
            throw new RuntimeException("无权限，仅社团管理员可操作");
        if (description != null) club.setDescription(description);
        if (logo != null) club.setLogo(logo);
        clubDAO.updateById(club);
    }

    @Override
    @Transactional
    public void rejectApplication(Long adminId, Long memberId, boolean isSystemAdmin) {
        ClubMember m = memberDAO.selectById(memberId);
        if (m == null || !"pending".equals(m.getStatus())) throw new RuntimeException("申请不存在");
        if (!isSystemAdmin) {
            Club club = clubDAO.selectById(m.getClubId());
            if (club == null || !club.getAdminId().equals(adminId)) throw new RuntimeException("无权限");
        }
        m.setStatus("rejected");
        m.setApproveTime(LocalDateTime.now());
        memberDAO.updateById(m);
    }
}

