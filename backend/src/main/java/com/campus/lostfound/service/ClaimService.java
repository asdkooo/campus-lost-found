package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.ClaimDao;
import com.campus.lostfound.dto.ClaimDtos.ClaimVO;
import com.campus.lostfound.model.ClaimRecord;
import com.campus.lostfound.model.ClaimStatus;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.security.AuthContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClaimService {
    private final ClaimDao dao;
    private final LostItemService lostItemService;
    private final FoundItemService foundItemService;

    public ClaimService(ClaimDao dao, LostItemService lostItemService, FoundItemService foundItemService) {
        this.dao = dao;
        this.lostItemService = lostItemService;
        this.foundItemService = foundItemService;
    }

    static ClaimVO toVO(ClaimRecord c) {
        return new ClaimVO(c.id(), c.itemType(), c.itemId(), c.applicantId(), c.proof(), c.status(),
                c.reviewerId(), c.createdAt(), c.updatedAt());
    }

    private String itemStatus(String itemType, Long itemId) {
        if ("LOST".equals(itemType)) {
            return lostItemService.getEntity(itemId).status();
        }
        if ("FOUND".equals(itemType)) {
            return foundItemService.getEntity(itemId).status();
        }
        throw BizException.badRequest("itemType 只能为 LOST 或 FOUND");
    }

    public Long create(Long applicantId, String itemType, Long itemId, String proof) {
        if (!ItemStatus.PUBLISHED.equals(itemStatus(itemType, itemId))) {
            throw BizException.badRequest("只有已发布的物品可以申请认领");
        }
        return dao.insert(new ClaimRecord(null, itemType, itemId, applicantId, proof,
                ClaimStatus.PENDING, null, null, null));
    }

    public ClaimRecord getEntity(Long id) {
        ClaimRecord claim = dao.findById(id);
        if (claim == null) {
            throw BizException.notFound("认领单不存在");
        }
        return claim;
    }

    public ClaimVO get(Long id, Long operatorId) {
        ClaimRecord claim = getEntity(id);
        checkVisible(claim, operatorId);
        return toVO(claim);
    }

    public PageResult<ClaimVO> page(Long operatorId, String status, int page, int size) {
        Long applicantFilter = AuthContext.hasPermission("claim:review") ? null : operatorId;
        long total = dao.count(applicantFilter, status);
        List<ClaimVO> records = dao.page(applicantFilter, status, (page - 1) * size, size)
                .stream().map(ClaimService::toVO).toList();
        return new PageResult<>(total, page, size, records);
    }

    public void delete(Long id, Long operatorId) {
        ClaimRecord claim = getEntity(id);
        if (!claim.applicantId().equals(operatorId) && !AuthContext.hasPermission("user:manage")) {
            throw BizException.forbidden("只能删除自己的认领单");
        }
        dao.delete(id);
    }

    public void review(Long id, Long reviewerId, boolean approve) {
        ClaimRecord claim = getEntity(id);
        if (!ClaimStatus.PENDING.equals(claim.status())) {
            throw BizException.badRequest("认领单已处理，不能重复审核");
        }
        if (!approve) {
            dao.updateStatus(id, ClaimStatus.REJECTED, reviewerId);
            return;
        }
        if ("LOST".equals(claim.itemType())) {
            lostItemService.markClaimed(claim.itemId());
        } else if ("FOUND".equals(claim.itemType())) {
            foundItemService.markClaimed(claim.itemId());
        } else {
            throw BizException.badRequest("itemType 只能为 LOST 或 FOUND");
        }
        dao.updateStatus(id, ClaimStatus.APPROVED, reviewerId);
    }

    private void checkVisible(ClaimRecord claim, Long operatorId) {
        if (!claim.applicantId().equals(operatorId)
                && !AuthContext.hasPermission("claim:review")
                && !AuthContext.hasPermission("user:manage")) {
            throw BizException.forbidden("无权查看该认领单");
        }
    }
}
