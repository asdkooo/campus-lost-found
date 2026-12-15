package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.FoundItemDao;
import com.campus.lostfound.dto.ItemDtos.ItemRequest;
import com.campus.lostfound.dto.ItemDtos.FoundItemVO;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.FoundItem;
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

class FoundItemServiceTest {
    private FoundItemDao dao;
    private FoundItemService service;

    @BeforeEach
    void setUp() {
        dao = mock(FoundItemDao.class);
        service = new FoundItemService(dao);
    }

    @AfterEach
    void tearDown() {
        AuthContext.clear();
    }

    private FoundItem item(Long id, Long publisher, String status) {
        return new FoundItem(id, publisher, "雨伞", "雨具", "食堂", null, "蓝色长柄伞", null, status, null, null);
    }

    private ItemRequest req() {
        return new ItemRequest("雨伞", "雨具", "食堂", null, "蓝色长柄伞", null);
    }

    @Test
    void createSetsPendingReview() {
        when(dao.insert(any())).thenReturn(6L);
        Long id = service.create(4L, req());
        assertEquals(6L, id);
        ArgumentCaptor<FoundItem> captor = ArgumentCaptor.forClass(FoundItem.class);
        verify(dao).insert(captor.capture());
        assertEquals(ItemStatus.PENDING_REVIEW, captor.getValue().status());
        assertEquals(4L, captor.getValue().publisherId());
    }

    @Test
    void reviewApprovePublishes() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PENDING_REVIEW));
        service.review(1L, true);
        verify(dao).updateStatus(1L, ItemStatus.PUBLISHED);
    }

    @Test
    void reviewReject() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PENDING_REVIEW));
        service.review(1L, false);
        verify(dao).updateStatus(1L, ItemStatus.REJECTED);
    }

    @Test
    void reviewIllegalWhenPublished() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.review(1L, true));
        assertEquals(400, e.getCode());
        verify(dao, never()).updateStatus(any(), any());
    }

    @Test
    void updateByOwnerOk() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PUBLISHED));
        service.update(1L, 4L, req());
        verify(dao).update(any());
    }

    @Test
    void updateByOtherUserForbidden() {
        AuthContext.set(new AuthContext.CurrentUser(9L, "other", Set.of("student"), Set.of("found:update")));
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.update(1L, 9L, req()));
        assertEquals(403, e.getCode());
        verify(dao, never()).update(any());
    }

    @Test
    void deleteByOtherUserForbidden() {
        AuthContext.set(new AuthContext.CurrentUser(9L, "other", Set.of("student"), Set.of("found:delete")));
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PUBLISHED));
        BizException e = assertThrows(BizException.class, () -> service.delete(1L, 9L));
        assertEquals(403, e.getCode());
        verify(dao, never()).delete(any());
    }

    @Test
    void pageReturnsTotalAndRecords() {
        when(dao.count(ItemStatus.PUBLISHED, "伞")).thenReturn(1L);
        when(dao.page(ItemStatus.PUBLISHED, "伞", 0, 10))
                .thenReturn(List.of(item(1L, 4L, ItemStatus.PUBLISHED)));
        PageResult<FoundItemVO> result = service.page(ItemStatus.PUBLISHED, "伞", 1, 10);
        assertEquals(1L, result.total());
        assertEquals(1, result.records().size());
        assertEquals("雨伞", result.records().get(0).name());
    }

    @Test
    void markClaimedFromPublished() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PUBLISHED));
        service.markClaimed(1L);
        verify(dao).updateStatus(1L, ItemStatus.CLAIMED);
    }

    @Test
    void markClaimedIllegalWhenPendingReview() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.PENDING_REVIEW));
        BizException e = assertThrows(BizException.class, () -> service.markClaimed(1L));
        assertEquals(400, e.getCode());
        verify(dao, never()).updateStatus(any(), any());
    }

    @Test
    void markReturnedFromClaimed() {
        when(dao.findById(1L)).thenReturn(item(1L, 4L, ItemStatus.CLAIMED));
        service.markReturned(1L);
        verify(dao).updateStatus(1L, ItemStatus.RETURNED);
    }

    @Test
    void getNotFound() {
        when(dao.findById(99L)).thenReturn(null);
        BizException e = assertThrows(BizException.class, () -> service.get(99L));
        assertEquals(404, e.getCode());
    }
}
