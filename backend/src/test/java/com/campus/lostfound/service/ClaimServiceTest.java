package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.ClaimDao;
import com.campus.lostfound.dto.ClaimDtos.ClaimVO;
import com.campus.lostfound.model.ClaimRecord;
import com.campus.lostfound.model.ClaimStatus;
import com.campus.lostfound.model.FoundItem;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.LostItem;
import com.campus.lostfound.security.AuthContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClaimServiceTest {
    private ClaimDao dao;
    private LostItemService lostItemService;
    private FoundItemService foundItemService;
    private ClaimService service;

    @BeforeEach
    void setUp() {
        dao = mock(ClaimDao.class);
        lostItemService = mock(LostItemService.class);
        foundItemService = mock(FoundItemService.class);
        service = new ClaimService(dao, lostItemService, foundItemService);
    }

    @AfterEach
    void tearDown() {
        AuthContext.clear();
    }

    private LostItem lost(String status) {
        return new LostItem(1L, 8L, "钱包", "钱包", "图书馆", null, "", null, status, null, null);
    }

    private ClaimRecord claim(String status) {
        return new ClaimRecord(1L, "LOST", 1L, 3L, "proof", status, null, null, null);
    }

    @Test
    void createOnPublishedItem() {
        when(lostItemService.getEntity(1L)).thenReturn(lost(ItemStatus.PUBLISHED));
        when(dao.insert(any())).thenReturn(7L);
        Long id = service.create(3L, "LOST", 1L, "校园卡在里面");
        assertEquals(7L, id);
    }

    @Test
    void createOnPendingReviewItemFails() {
        when(lostItemService.getEntity(1L)).thenReturn(lost(ItemStatus.PENDING_REVIEW));
        BizException e = assertThrows(BizException.class,
                () -> service.create(3L, "LOST", 1L, "proof"));
        assertEquals(400, e.getCode());
        verify(dao, never()).insert(any());
    }

    @Test
    void createWithBadItemTypeFails() {
        BizException e = assertThrows(BizException.class,
                () -> service.create(3L, "OTHER", 1L, "proof"));
        assertEquals(400, e.getCode());
    }

    @Test
    void reviewApproveMarksItemClaimed() {
        when(dao.findById(1L)).thenReturn(claim(ClaimStatus.PENDING));
        service.review(1L, 2L, true);
        verify(lostItemService).markClaimed(1L);
        verify(dao).updateStatus(1L, ClaimStatus.APPROVED, 2L);
    }

    @Test
    void reviewRejectKeepsItemUntouched() {
        when(dao.findById(1L)).thenReturn(claim(ClaimStatus.PENDING));
        service.review(1L, 2L, false);
        verify(dao).updateStatus(1L, ClaimStatus.REJECTED, 2L);
        verify(lostItemService, never()).markClaimed(any());
    }

    @Test
    void reviewAlreadyProcessedFails() {
        when(dao.findById(1L)).thenReturn(claim(ClaimStatus.APPROVED));
        BizException e = assertThrows(BizException.class, () -> service.review(1L, 2L, true));
        assertEquals(400, e.getCode());
    }

    @Test
    void pageForStudentFiltersSelf() {
        AuthContext.set(new AuthContext.CurrentUser(3L, "student", Set.of("student"), Set.of("claim:view")));
        when(dao.count(3L, null)).thenReturn(1L);
        when(dao.page(3L, null, 0, 10)).thenReturn(List.of(claim(ClaimStatus.PENDING)));
        PageResult<ClaimVO> result = service.page(3L, null, 1, 10);
        assertEquals(1L, result.total());
        assertEquals(3L, result.records().get(0).applicantId());
    }

    @Test
    void deleteOtherUsersClaimForbidden() {
        AuthContext.set(new AuthContext.CurrentUser(9L, "other", Set.of("student"), Set.of("claim:create")));
        when(dao.findById(1L)).thenReturn(claim(ClaimStatus.PENDING));
        BizException e = assertThrows(BizException.class, () -> service.delete(1L, 9L));
        assertEquals(403, e.getCode());
        verify(dao, never()).delete(any());
    }

    @Test
    void createOnFoundItem() {
        when(foundItemService.getEntity(2L)).thenReturn(
                new FoundItem(2L, 8L, "雨伞", "日用品", "教学楼", null, "", null, ItemStatus.PUBLISHED, null, null));
        when(dao.insert(any())).thenReturn(9L);
        Long id = service.create(3L, "FOUND", 2L, "伞柄有姓名贴");
        assertEquals(9L, id);
    }
}
