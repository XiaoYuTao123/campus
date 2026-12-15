package com.compus.compusplatform.module7_library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module7_library.dao.BookDAO;
import com.compus.compusplatform.module7_library.dao.BorrowDAO;
import com.compus.compusplatform.module7_library.entity.Book;
import com.compus.compusplatform.module7_library.entity.BorrowRecord;
import com.compus.compusplatform.module7_library.service.LibraryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class LibraryServiceImpl implements LibraryService {

    private final BookDAO bookDAO;
    private final BorrowDAO borrowDAO;
    private final UserDAO userDAO;

    public LibraryServiceImpl(BookDAO bookDAO, BorrowDAO borrowDAO, UserDAO userDAO) {
        this.bookDAO = bookDAO;
        this.borrowDAO = borrowDAO;
        this.userDAO = userDAO;
    }

    @Override
    public PageResult<Book> searchBooks(int page, String keyword, String category) {
        LambdaQueryWrapper<Book> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            qw.and(w -> w.like(Book::getTitle, keyword).or().like(Book::getAuthor, keyword));
        if (category != null && !category.isEmpty()) qw.eq(Book::getCategory, category);
        qw.orderByDesc(Book::getCreateTime);
        Page<Book> p = bookDAO.selectPage(new Page<>(page, 10), qw);
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public PageResult<Book> listBooks(int page, String category) {
        LambdaQueryWrapper<Book> qw = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) qw.eq(Book::getCategory, category);
        Page<Book> p = bookDAO.selectPage(new Page<>(page, 10), qw);
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public Book getBookDetail(Long bookId) {
        return bookDAO.selectById(bookId);
    }

    @Override
    @Transactional
    public BorrowRecord borrowBook(Long userId, Long bookId) {
        Book book = bookDAO.selectById(bookId);
        if (book == null) throw new RuntimeException("图书不存在");
        if (book.getAvailableCopies() <= 0) throw new RuntimeException("库存不足");
        // 防重复借阅同一本书
        Long sameBook = borrowDAO.selectCount(new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getUserId, userId).eq(BorrowRecord::getBookId, bookId).in(BorrowRecord::getStatus, "pending", "borrowed"));
        if (sameBook > 0) throw new RuntimeException("您已借过此书，请勿重复借阅");
        Long count = borrowDAO.selectCount(new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getUserId, userId).in(BorrowRecord::getStatus, "pending", "borrowed"));
        if (count >= 5) throw new RuntimeException("已达借阅上限(5本)");
        // 借书时立即扣减库存
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookDAO.updateById(book);
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(30));
        record.setStatus("pending");
        record.setFineAmount(BigDecimal.ZERO);
        record.setRenewCount(0);
        record.setCreateTime(LocalDateTime.now());
        borrowDAO.insert(record);
        return record;
    }

    @Override
    @Transactional
    public void returnBook(Long userId, Long borrowId) {
        BorrowRecord record = borrowDAO.selectById(borrowId);
        if (record == null || !record.getUserId().equals(userId)) throw new RuntimeException("借阅记录不存在");
        record.setStatus("returned");
        record.setReturnDate(LocalDateTime.now());
        // Calculate fine for overdue
        if (LocalDateTime.now().isAfter(record.getDueDate())) {
            long days = java.time.Duration.between(record.getDueDate(), LocalDateTime.now()).toDays();
            record.setFineAmount(BigDecimal.valueOf(days * 0.5));
        }
        borrowDAO.updateById(record);
        Book book = bookDAO.selectById(record.getBookId());
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookDAO.updateById(book);
    }

    @Override
    public BorrowRecord renewBook(Long userId, Long borrowId) {
        BorrowRecord record = borrowDAO.selectById(borrowId);
        if (record == null || !record.getUserId().equals(userId)) throw new RuntimeException("借阅记录不存在");
        if (!"borrowed".equals(record.getStatus())) throw new RuntimeException("只能续借在借图书");
        if (record.getRenewCount() >= 2) throw new RuntimeException("已达续借上限(2次)");
        record.setDueDate(record.getDueDate().plusDays(15));
        record.setRenewCount(record.getRenewCount() + 1);
        borrowDAO.updateById(record);
        return record;
    }

    @Override
    public void reserveBook(Long userId, Long bookId) {
        // Simplified: reservation is just a placeholder
    }

    @Override
    public PageResult<BorrowRecord> listMyBorrows(Long userId, int page) {
        LambdaQueryWrapper<BorrowRecord> qw = new LambdaQueryWrapper<>();
        qw.eq(BorrowRecord::getUserId, userId).orderByDesc(BorrowRecord::getCreateTime);
        Page<BorrowRecord> p = borrowDAO.selectPage(new Page<>(page, 10), qw);
        for (BorrowRecord r : p.getRecords()) {
            Book book = bookDAO.selectById(r.getBookId());
            if (book != null) r.setBookTitle(book.getTitle());
        }
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public PageResult<BorrowRecord> listAllBorrows(int page) {
        Page<BorrowRecord> p = borrowDAO.selectPage(new Page<>(page, 10), new LambdaQueryWrapper<BorrowRecord>().orderByDesc(BorrowRecord::getCreateTime));
        for (BorrowRecord r : p.getRecords()) {
            Book book = bookDAO.selectById(r.getBookId());
            if (book != null) r.setBookTitle(book.getTitle());
            var user = userDAO.selectById(r.getUserId());
            if (user != null) r.setUserName(user.getNickname());
        }
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public Book addBook(Book book) {
        if (book.getTotalCopies() == null) book.setTotalCopies(1);
        if (book.getAvailableCopies() == null) book.setAvailableCopies(book.getTotalCopies());
        bookDAO.insert(book);
        return book;
    }

    @Override
    public Book updateBook(Long id, Book book) {
        Book exist = bookDAO.selectById(id);
        if (exist == null) throw new RuntimeException("图书不存在");
        if (book.getTitle() != null) exist.setTitle(book.getTitle());
        if (book.getAuthor() != null) exist.setAuthor(book.getAuthor());
        if (book.getIsbn() != null) exist.setIsbn(book.getIsbn());
        if (book.getPublisher() != null) exist.setPublisher(book.getPublisher());
        if (book.getCategory() != null) exist.setCategory(book.getCategory());
        if (book.getDescription() != null) exist.setDescription(book.getDescription());
        if (book.getCoverImage() != null) exist.setCoverImage(book.getCoverImage());
        if (book.getLocation() != null) exist.setLocation(book.getLocation());
        if (book.getTotalCopies() != null) exist.setTotalCopies(book.getTotalCopies());
        if (book.getAvailableCopies() != null) exist.setAvailableCopies(book.getAvailableCopies());
        bookDAO.updateById(exist);
        return exist;
    }

    @Override
    public void deleteBook(Long id) {
        Book book = bookDAO.selectById(id);
        if (book == null) throw new RuntimeException("图书不存在");
        bookDAO.deleteById(id);
    }

    public java.util.List<BorrowRecord> listPendingBorrows() {
        var list = borrowDAO.selectList(new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getStatus, "pending").orderByAsc(BorrowRecord::getCreateTime));
        for (BorrowRecord r : list) {
            Book book = bookDAO.selectById(r.getBookId());
            if (book != null) r.setBookTitle(book.getTitle());
        }
        return list;
    }

    @Transactional
    public void approveBorrow(Long borrowId) {
        BorrowRecord r = borrowDAO.selectById(borrowId);
        if (r == null || !"pending".equals(r.getStatus())) throw new RuntimeException("申请不存在");
        r.setStatus("borrowed");
        r.setBorrowDate(LocalDateTime.now());
        r.setDueDate(LocalDateTime.now().plusDays(30));
        borrowDAO.updateById(r);
    }

    @Transactional
    public void rejectBorrow(Long borrowId) {
        BorrowRecord r = borrowDAO.selectById(borrowId);
        if (r == null || !"pending".equals(r.getStatus())) throw new RuntimeException("申请不存在");
        Book book = bookDAO.selectById(r.getBookId());
        if (book != null) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookDAO.updateById(book);
        }
        r.setStatus("rejected");
        borrowDAO.updateById(r);
    }

    @Override
    public void deleteBorrow(Long borrowId) {
        BorrowRecord r = borrowDAO.selectById(borrowId);
        if (r == null) throw new RuntimeException("记录不存在");
        if ("pending".equals(r.getStatus())) {
            Book book = bookDAO.selectById(r.getBookId());
            if (book != null) {
                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookDAO.updateById(book);
            }
            borrowDAO.deleteById(borrowId);
            return;
        }
        if (!"returned".equals(r.getStatus()) && !"rejected".equals(r.getStatus()))
            throw new RuntimeException("仅可删除已完成或已取消的记录");
        borrowDAO.deleteById(borrowId);
    }
}

