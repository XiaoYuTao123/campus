package com.compus.compusplatform.module5_lostfound.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module5_lostfound.entity.FoundItem;
import com.compus.compusplatform.module5_lostfound.entity.LostItem;

public interface LostFoundService {
    LostItem publishLost(Long uid, LostItem lostItem);

    FoundItem publishFound(Long uid, FoundItem i);

    PageResult<LostItem> listLost(int p, String c, String k);

    PageResult<FoundItem> listFound(int p, String c, String k);

    LostItem getLostDetail(Long id);

    FoundItem getFoundDetail(Long id);

    Object matchLost(Long lostId);

    Object matchFound(Long foundId);

    void confirmReturn(Long id, String type);

    void updateLost(Long uid, Long id, LostItem i);

    void updateFound(Long uid, Long id, FoundItem i);

    void deleteLost(Long uid, Long id);

    void deleteFound(Long uid, Long id);

    Object sendClaimRequest(Long uid, Long foundItemId);

    Object listMyClaimRequests(Long uid);

    void approveClaim(Long uid, Long id);

    void rejectClaim(Long uid, Long id);
}
