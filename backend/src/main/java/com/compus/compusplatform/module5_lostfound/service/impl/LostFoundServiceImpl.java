package com.compus.compusplatform.module5_lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module5_lostfound.dao.ClaimRequestDAO;
import com.compus.compusplatform.module5_lostfound.dao.FoundItemDAO;
import com.compus.compusplatform.module5_lostfound.dao.LostItemDAO;
import com.compus.compusplatform.module5_lostfound.entity.ClaimRequest;
import com.compus.compusplatform.module5_lostfound.entity.FoundItem;
import com.compus.compusplatform.module5_lostfound.entity.LostItem;
import com.compus.compusplatform.module5_lostfound.service.LostFoundService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LostFoundServiceImpl implements LostFoundService {
    private final LostItemDAO lostDAO;
    private final FoundItemDAO foundDAO;
    private final ClaimRequestDAO claimDAO;
    private final UserDAO userDAO;

    public LostFoundServiceImpl(LostItemDAO lostDAO, FoundItemDAO foundDAO, ClaimRequestDAO claimDAO, UserDAO userDAO) {
        this.lostDAO = lostDAO;
        this.foundDAO = foundDAO;
        this.claimDAO = claimDAO;
        this.userDAO = userDAO;
    }

    private void fillLostNames(List<LostItem> items) {
        for (LostItem i : items) {
            var u = userDAO.selectById(i.getUserId());
            if (u != null) i.setUserName(u.getNickname());
        }
    }

    private void fillFoundNames(List<FoundItem> items) {
        for (FoundItem i : items) {
            var u = userDAO.selectById(i.getUserId());
            if (u != null) i.setUserName(u.getNickname());
        }
    }

    @Override
    public LostItem publishLost(Long userId, LostItem item) {
        item.setUserId(userId);
        item.setStatus("open");
        item.setCreateTime(LocalDateTime.now());
        lostDAO.insert(item);
        return item;
    }

    @Override
    public FoundItem publishFound(Long userId, FoundItem item) {
        item.setUserId(userId);
        item.setStatus("unclaimed");
        item.setCreateTime(LocalDateTime.now());
        foundDAO.insert(item);
        return item;
    }

    @Override
    public PageResult<LostItem> listLost(int page, String category, String keyword) {
        var qw = new LambdaQueryWrapper<LostItem>().eq(LostItem::getStatus, "open");
        if (category != null && !category.isEmpty()) qw.eq(LostItem::getCategory, category);
        if (keyword != null && !keyword.isEmpty()) qw.like(LostItem::getTitle, keyword);
        var p = lostDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(LostItem::getCreateTime));
        fillLostNames(p.getRecords());
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public PageResult<FoundItem> listFound(int page, String category, String keyword) {
        var qw = new LambdaQueryWrapper<FoundItem>().eq(FoundItem::getStatus, "unclaimed");
        if (category != null && !category.isEmpty()) qw.eq(FoundItem::getCategory, category);
        if (keyword != null && !keyword.isEmpty()) qw.like(FoundItem::getTitle, keyword);
        var p = foundDAO.selectPage(new Page<>(page, 10), qw.orderByDesc(FoundItem::getCreateTime));
        fillFoundNames(p.getRecords());
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public LostItem getLostDetail(Long id) {
        return lostDAO.selectById(id);
    }

    @Override
    public FoundItem getFoundDetail(Long id) {
        return foundDAO.selectById(id);
    }

    @Override
    public List<FoundItem> matchLost(Long lostId) {
        LostItem lost = lostDAO.selectById(lostId);
        if (lost == null) return List.of();
        // 先按分类匹配，再按标题关键词搜索
        var qw = new LambdaQueryWrapper<FoundItem>()
                .eq(FoundItem::getStatus, "unclaimed")
                .and(w -> w.eq(FoundItem::getCategory, lost.getCategory())
                        .or().like(FoundItem::getTitle, lost.getTitle() != null && lost.getTitle().length() > 1
                                ? lost.getTitle().substring(0, lost.getTitle().length() - 1) : lost.getTitle()))
                .last("LIMIT 10");
        var list = foundDAO.selectList(qw);
        fillFoundNames(list);
        return list;
    }

    @Override
    public void confirmReturn(Long itemId, String type) {
        if ("lost".equals(type)) {
            LostItem i = lostDAO.selectById(itemId);
            i.setStatus("found");
            lostDAO.updateById(i);
        } else {
            FoundItem i = foundDAO.selectById(itemId);
            i.setStatus("claimed");
            foundDAO.updateById(i);
        }
    }

    @Override
    public void updateLost(Long userId, Long id, LostItem updated) {
        LostItem i = lostDAO.selectById(id);
        if (i == null || !i.getUserId().equals(userId)) throw new RuntimeException("仅发布者可编辑");
        if (updated.getTitle() != null) i.setTitle(updated.getTitle());
        if (updated.getDescription() != null) i.setDescription(updated.getDescription());
        if (updated.getCategory() != null) i.setCategory(updated.getCategory());
        if (updated.getImage() != null) i.setImage(updated.getImage());
        lostDAO.updateById(i);
    }

    @Override
    public void updateFound(Long userId, Long id, FoundItem updated) {
        FoundItem i = foundDAO.selectById(id);
        if (i == null || !i.getUserId().equals(userId)) throw new RuntimeException("仅发布者可编辑");
        if (updated.getTitle() != null) i.setTitle(updated.getTitle());
        if (updated.getDescription() != null) i.setDescription(updated.getDescription());
        if (updated.getCategory() != null) i.setCategory(updated.getCategory());
        if (updated.getImage() != null) i.setImage(updated.getImage());
        foundDAO.updateById(i);
    }

    @Override
    public void deleteLost(Long userId, Long id) {
        LostItem i = lostDAO.selectById(id);
        if (i == null || !i.getUserId().equals(userId)) throw new RuntimeException("仅发布者可删除");
        lostDAO.deleteById(id);
    }

    @Override
    public List<LostItem> matchFound(Long foundId) {
        FoundItem found = foundDAO.selectById(foundId);
        if (found == null) return List.of();
        var qw = new LambdaQueryWrapper<LostItem>()
                .eq(LostItem::getStatus, "open")
                .and(w -> w.eq(LostItem::getCategory, found.getCategory())
                        .or().like(LostItem::getTitle, found.getTitle() != null && found.getTitle().length() > 1
                                ? found.getTitle().substring(0, found.getTitle().length() - 1) : found.getTitle()))
                .last("LIMIT 10");
        var list = lostDAO.selectList(qw);
        fillLostNames(list);
        return list;
    }

    @Override
    public void deleteFound(Long userId, Long id) {
        FoundItem i = foundDAO.selectById(id);
        if (i == null || !i.getUserId().equals(userId)) throw new RuntimeException("仅发布者可删除");
        foundDAO.deleteById(id);
    }

    //认领请求
    @Override
    public ClaimRequest sendClaimRequest(Long requesterId, Long foundItemId) {
        FoundItem found = foundDAO.selectById(foundItemId);
        if (found == null) throw new RuntimeException("该物品不存在");
        if (found.getUserId().equals(requesterId)) throw new RuntimeException("无法认领自己发布的物品");

        // 检查是否已有待处理的请求
        var exist = claimDAO.selectOne(new LambdaQueryWrapper<ClaimRequest>()
                .eq(ClaimRequest::getRequesterId, requesterId)
                .eq(ClaimRequest::getFoundItemId, foundItemId)
                .eq(ClaimRequest::getStatus, "pending"));
        if (exist != null) throw new RuntimeException("已发送认领请求，等待对方确认");

        ClaimRequest c = new ClaimRequest();
        c.setFoundItemId(foundItemId);
        c.setRequesterId(requesterId);
        c.setOwnerId(found.getUserId());
        c.setStatus("pending");
        c.setCreateTime(LocalDateTime.now());
        claimDAO.insert(c);
        return c;
    }

    @Override
    public List<ClaimRequest> listMyClaimRequests(Long userId) {
        var list = claimDAO.selectList(new LambdaQueryWrapper<ClaimRequest>()
                .eq(ClaimRequest::getOwnerId, userId).eq(ClaimRequest::getStatus, "pending")
                .orderByDesc(ClaimRequest::getCreateTime));
        return list;
    }

    @Override
    public void approveClaim(Long ownerId, Long claimId) {
        ClaimRequest c = claimDAO.selectById(claimId);
        if (c == null || !c.getOwnerId().equals(ownerId)) throw new RuntimeException("无权限");
        // 标记拾物为已认领
        FoundItem found = foundDAO.selectById(c.getFoundItemId());
        if (found != null) {
            found.setStatus("claimed");
            foundDAO.updateById(found);
        }
        c.setStatus("approved");
        claimDAO.updateById(c);
    }

    @Override
    public void rejectClaim(Long ownerId, Long claimId) {
        ClaimRequest c = claimDAO.selectById(claimId);
        if (c == null || !c.getOwnerId().equals(ownerId)) throw new RuntimeException("无权限");
        c.setStatus("rejected");
        claimDAO.updateById(c);
    }
}
