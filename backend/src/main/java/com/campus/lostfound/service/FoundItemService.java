package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.FoundItemDao;
import com.campus.lostfound.dto.ItemDtos.ItemRequest;
import com.campus.lostfound.dto.ItemDtos.FoundItemVO;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.FoundItem;
import com.campus.lostfound.security.AuthContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoundItemService {
    private final FoundItemDao dao;

    public FoundItemService(FoundItemDao dao) {
        this.dao = dao;
    }

    static FoundItemVO toVO(FoundItem i) {
        return new FoundItemVO(i.id(), i.publisherId(), i.name(), i.category(), i.place(), i.eventTime(),
                i.description(), i.image(), i.status(), i.createdAt(), i.updatedAt());
    }

    public Long create(Long publisherId, ItemRequest req) {
        return dao.insert(new FoundItem(null, publisherId, req.name(), req.category(), req.place(),
                req.eventTime(), req.description(), req.image(), ItemStatus.PENDING_REVIEW, null, null));
    }

    public FoundItem getEntity(Long id) {
        FoundItem item = dao.findById(id);
        if (item == null) {
            throw BizException.notFound("拾物不存在");
        }
        return item;
    }

    public FoundItemVO get(Long id) {
        return toVO(getEntity(id));
    }

    public PageResult<FoundItemVO> page(String status, String keyword, int page, int size) {
        long total = dao.count(status, keyword);
        List<FoundItemVO> records = dao.page(status, keyword, (page - 1) * size, size)
                .stream().map(FoundItemService::toVO).toList();
        return new PageResult<>(total, page, size, records);
    }

    public void update(Long id, Long operatorId, ItemRequest req) {
        FoundItem item = getEntity(id);
        checkOwner(item.publisherId(), operatorId);
        dao.update(new FoundItem(id, item.publisherId(), req.name(), req.category(), req.place(),
                req.eventTime(), req.description(), req.image(), item.status(), item.createdAt(), item.updatedAt()));
    }

    public void delete(Long id, Long operatorId) {
        FoundItem item = getEntity(id);
        checkOwner(item.publisherId(), operatorId);
        dao.delete(id);
    }

    public void review(Long id, boolean approve) {
        FoundItem item = getEntity(id);
        if (!ItemStatus.PENDING_REVIEW.equals(item.status())) {
            throw BizException.badRequest("当前状态不允许审核");
        }
        dao.updateStatus(id, approve ? ItemStatus.PUBLISHED : ItemStatus.REJECTED);
    }

    public void markReturned(Long id) {
        FoundItem item = getEntity(id);
        if (!ItemStatus.CLAIMED.equals(item.status())) {
            throw BizException.badRequest("只有已认领的物品可以确认归还");
        }
        dao.updateStatus(id, ItemStatus.RETURNED);
    }

    public void markClaimed(Long id) {
        FoundItem item = getEntity(id);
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
