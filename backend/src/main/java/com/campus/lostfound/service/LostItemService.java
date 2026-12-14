package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.LostItemDao;
import com.campus.lostfound.dto.ItemDtos.ItemRequest;
import com.campus.lostfound.dto.ItemDtos.LostItemVO;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.LostItem;
import com.campus.lostfound.security.AuthContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LostItemService {
    private final LostItemDao dao;

    public LostItemService(LostItemDao dao) {
        this.dao = dao;
    }

    static LostItemVO toVO(LostItem i) {
        return new LostItemVO(i.id(), i.publisherId(), i.name(), i.category(), i.place(), i.eventTime(),
                i.description(), i.image(), i.status(), i.createdAt(), i.updatedAt());
    }

    public Long create(Long publisherId, ItemRequest req) {
        return dao.insert(new LostItem(null, publisherId, req.name(), req.category(), req.place(),
                req.eventTime(), req.description(), req.image(), ItemStatus.PENDING_REVIEW, null, null));
    }

    public LostItem getEntity(Long id) {
        LostItem item = dao.findById(id);
        if (item == null) {
            throw BizException.notFound("失物不存在");
        }
        return item;
    }

    public LostItemVO get(Long id) {
        return toVO(getEntity(id));
    }

    public PageResult<LostItemVO> page(String status, String keyword, int page, int size) {
        long total = dao.count(status, keyword);
        List<LostItemVO> records = dao.page(status, keyword, (page - 1) * size, size)
                .stream().map(LostItemService::toVO).toList();
        return new PageResult<>(total, page, size, records);
    }

    public void update(Long id, Long operatorId, ItemRequest req) {
        LostItem item = getEntity(id);
        checkOwner(item.publisherId(), operatorId);
        dao.update(new LostItem(id, item.publisherId(), req.name(), req.category(), req.place(),
                req.eventTime(), req.description(), req.image(), item.status(), item.createdAt(), item.updatedAt()));
    }

    public void delete(Long id, Long operatorId) {
        LostItem item = getEntity(id);
        checkOwner(item.publisherId(), operatorId);
        dao.delete(id);
    }

    public void review(Long id, boolean approve) {
        LostItem item = getEntity(id);
        if (!ItemStatus.PENDING_REVIEW.equals(item.status())) {
            throw BizException.badRequest("当前状态不允许审核");
        }
        dao.updateStatus(id, approve ? ItemStatus.PUBLISHED : ItemStatus.REJECTED);
    }

    public void markReturned(Long id) {
        LostItem item = getEntity(id);
        if (!ItemStatus.CLAIMED.equals(item.status())) {
            throw BizException.badRequest("只有已认领的物品可以确认归还");
        }
        dao.updateStatus(id, ItemStatus.RETURNED);
    }

    public void markClaimed(Long id) {
        LostItem item = getEntity(id);
        if (!ItemStatus.PUBLISHED.equals(item.status())) {
            throw BizException.badRequest("只有已发布的物品可以被认领");
        }
        dao.updateStatus(id, ItemStatus.CLAIMED);
    }

    static void checkOwner(Long ownerId, Long operatorId) {
        if (!ownerId.equals(operatorId) && !AuthContext.hasPermission("user:manage")) {
            throw BizException.forbidden("只能操作自己的数据");
        }
    }
}
