package com.compus.compusplatform.module7_library.service;


import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module7_library.entity.Book;
import com.compus.compusplatform.module7_library.entity.BorrowRecord;


public interface LibraryService {

    PageResult<Book> searchBooks(int page, String keyword, String category);

    Book getBookDetail(Long bookId);

    BorrowRecord borrowBook(Long userId, Long bookId);

    void returnBook(Long userId, Long borrowId);

    BorrowRecord renewBook(Long userId, Long borrowId);

    void reserveBook(Long userId, Long bookId);

    PageResult<BorrowRecord> listMyBorrows(Long userId, int page);

    PageResult<BorrowRecord> listAllBorrows(int page);

    PageResult<Book> listBooks(int page, String category);

    Book addBook(Book book);

    Book updateBook(Long id, Book book);

    void deleteBook(Long id);

    java.util.List<BorrowRecord> listPendingBorrows();

    void approveBorrow(Long borrowId);

    void rejectBorrow(Long borrowId);

    void deleteBorrow(Long borrowId);

}
