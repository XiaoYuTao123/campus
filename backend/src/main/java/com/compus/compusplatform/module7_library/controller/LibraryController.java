package com.compus.compusplatform.module7_library.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module7_library.entity.Book;
import com.compus.compusplatform.module7_library.entity.BorrowRecord;
import com.compus.compusplatform.module7_library.service.LibraryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService service;
    private final JwtUtil jwtUtil;

    public LibraryController(LibraryService service, JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    private Long uid(String auth) {
        return jwtUtil.getUserId(auth.substring(7));
    }

    @GetMapping("/books")
    public Result<PageResult<Book>> search(@RequestParam(defaultValue = "1") int page, @RequestParam(required = false) String keyword, @RequestParam(required = false) String category) {
        return Result.ok(service.searchBooks(page, keyword, category));
    }

    @GetMapping("/book/{id}")
    public Result<Book> detail(@PathVariable Long id) {
        return Result.ok(service.getBookDetail(id));
    }

    @PostMapping("/borrow/{bookId}")
    public Result<BorrowRecord> borrow(@PathVariable Long bookId, @RequestHeader("Authorization") String auth) {
        return Result.ok(service.borrowBook(uid(auth), bookId));
    }

    @PostMapping("/return/{borrowId}")
    public Result<?> returnBook(@PathVariable Long borrowId, @RequestHeader("Authorization") String auth) {
        service.returnBook(uid(auth), borrowId);
        return Result.ok();
    }

    @PostMapping("/renew/{borrowId}")
    public Result<BorrowRecord> renew(@PathVariable Long borrowId, @RequestHeader("Authorization") String auth) {
        return Result.ok(service.renewBook(uid(auth), borrowId));
    }

    @PostMapping("/reserve/{bookId}")
    public Result<?> reserve(@PathVariable Long bookId, @RequestHeader("Authorization") String auth) {
        service.reserveBook(uid(auth), bookId);
        return Result.ok();
    }

    @GetMapping("/borrows")
    public Result<PageResult<BorrowRecord>> myBorrows(@RequestParam(defaultValue = "1") int page, @RequestHeader("Authorization") String auth) {
        return Result.ok(service.listMyBorrows(uid(auth), page));
    }

    @GetMapping("/all-borrows")
    public Result<PageResult<BorrowRecord>> allBorrows(@RequestParam(defaultValue = "1") int page) {
        return Result.ok(service.listAllBorrows(page));
    }

    // 图书CRUD（admin/librarian）
    @PostMapping("/book")
    public Result<Book> addBook(@RequestBody Book book) {
        return Result.ok(service.addBook(book));
    }

    @PutMapping("/book/{id}")
    public Result<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        return Result.ok(service.updateBook(id, book));
    }

    @DeleteMapping("/book/{id}")
    public Result<?> deleteBook(@PathVariable Long id) {
        service.deleteBook(id);
        return Result.ok();
    }

    // 借阅审批（librarian/admin）
    @GetMapping("/pending-borrows")
    public Result<?> pendingBorrows() {
        return Result.ok(service.listPendingBorrows());
    }

    @PostMapping("/approve-borrow/{id}")
    public Result<?> approveBorrow(@PathVariable Long id) {
        service.approveBorrow(id);
        return Result.ok();
    }

    @PostMapping("/reject-borrow/{id}")
    public Result<?> rejectBorrow(@PathVariable Long id) {
        service.rejectBorrow(id);
        return Result.ok();
    }

    @DeleteMapping("/borrow/{id}")
    public Result<?> deleteBorrow(@PathVariable Long id) {
        service.deleteBorrow(id);
        return Result.ok();
    }
}

