package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.LostItemDao;
import com.campus.lostfound.dto.ItemDtos.ItemRequest;
import com.campus.lostfound.dto.ItemDtos.LostItemVO;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.LostItem;
import com.campus.lostfound.security.AuthContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LostItemServiceTest {
    private LostItemDao dao;
    private LostItemService service;

    @BeforeEach
    void setUp() {
        dao = mock(LostItemDao.class);
        service = new LostItemService(dao);
    }

    @AfterEach
    void tearDown() {
        AuthContext.clear();
    }

    private LostItem item(Long id, Long publisher, String status) {
        return new LostItem(id, publisher, "钱包", "钱包", "图书馆", null, "黑色", null, status, null, null);
    }

    private ItemRequest req() {
        return new ItemRequest("钱包", "钱包", "图书馆", null, "黑色", null);
    }

    @Test
    void createSetsPendingReview() {
        when(dao.insert(any())).thenReturn(5L);
        Long id = service.create(3L, req());
        assertEquals(5L, id);
        ArgumentCaptor<LostItem> captor = ArgumentCaptor.forClass(LostItem.class);
        verify(dao).insert(captor.capture());
        assertEquals(ItemStatus.PENDING_REVIEW, captor.getValue().status());
        assertEquals(3L, captor.getValue().publisherId());
    }

    @Test
    void reviewApprovePublishes() {
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PENDING_REVIEW));
        service.review(1L, true);
        verify(dao).updateStatus(1L, ItemStatus.PUBLISHED);
    }

    @Test
    void reviewReject() {
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PENDING_REVIEW));
        service.review(1L, false);
        verify(dao).updateStatus(1L, ItemStatus.REJECTED);
    }

    @Test
    void reviewIllegalWhenPublished() {
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.review(1L, true));
        assertEquals(400, e.getCode());
        verify(dao, never()).updateStatus(any(), any());
    }

    @Test
    void updateByOwnerOk() {
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PUBLISHED));
        service.update(1L, 3L, req());
        verify(dao).update(any());
    }

    @Test
    void updateByOtherUserForbidden() {
        AuthContext.set(new AuthContext.CurrentUser(9L, "other", Set.of("student"), Set.of("lost:update")));
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.update(1L, 9L, req()));
        assertEquals(403, e.getCode());
        verify(dao, never()).update(any());
    }

    @Test
    void deleteByOtherUserForbidden() {
        AuthContext.set(new AuthContext.CurrentUser(9L, "other", Set.of("student"), Set.of("lost:delete")));
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.delete(1L, 9L));
        assertEquals(403, e.getCode());
        verify(dao, never()).delete(any());
    }

    @Test
    void pageReturnsTotalAndRecords() {
        when(dao.count(ItemStatus.PUBLISHED, null)).thenReturn(2L);
        when(dao.page(ItemStatus.PUBLISHED, null, 0, 10))
                .thenReturn(List.of(item(1L, 3L, ItemStatus.PUBLISHED), item(2L, 3L, ItemStatus.PUBLISHED)));
        PageResult<LostItemVO> result = service.page(ItemStatus.PUBLISHED, null, 1, 10);
        assertEquals(2L, result.total());
        assertEquals(2, result.records().size());
    }

    @Test
    void markReturnedFromClaimed() {
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.CLAIMED));
        service.markReturned(1L);
        verify(dao).updateStatus(1L, ItemStatus.RETURNED);
    }

    @Test
    void markReturnedIllegalWhenPublished() {
        when(dao.findById(1L)).thenReturn(item(1L, 3L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.markReturned(1L));
        assertEquals(400, e.getCode());
    }

    @Test
    void getNotFound() {
        when(dao.findById(99L)).thenReturn(null);
        BizException e = assertThrows(BizException.class, () -> service.get(99L));
        assertEquals(404, e.getCode());
    }
}
