package com.pao.laboratory12;

import com.pao.laboratory12.model.Author;
import com.pao.laboratory12.model.Book;
import com.pao.laboratory12.model.Reader;
import com.pao.laboratory12.repository.AuthorRepository;
import com.pao.laboratory12.repository.BookRepository;
import com.pao.laboratory12.repository.ReaderRepository;
import com.pao.laboratory12.service.AuditService;
import com.pao.laboratory12.service.LibraryService;
import com.pao.laboratory12.util.DatabaseConnection;
import com.pao.laboratory12.util.SchemaInitializer;

import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            SchemaInitializer.init(DatabaseConnection.getInstance().getConnection());
            runDemo();
            DatabaseConnection.getInstance().close();
        } catch (Exception e) {
            System.out.println("Demo Lab12 nu poate porni fara driver JDBC/config DB: " + e.getMessage());
        }
    }

    private static void runDemo() throws Exception {
        AuditService audit = AuditService.getInstance();
        AuthorRepository authorRepo = new AuthorRepository();
        BookRepository bookRepo = new BookRepository();
        ReaderRepository readerRepo = new ReaderRepository();
        LibraryService library = LibraryService.getInstance();

        Author author = new Author("Gabriel Garcia Marquez", "CO");
        authorRepo.save(author);
        audit.log("add_author");
        System.out.println("1. Autor adaugat: " + author);

        Book book1 = new Book("100 de ani de singuratate", author.getId());
        Book book2 = new Book("Dragostea in vremea holerei", author.getId());
        bookRepo.save(book1);
        bookRepo.save(book2);
        audit.log("add_book");
        System.out.println("2. Carti adaugate: " + book1 + ", " + book2);

        Reader reader = new Reader("Ion Popescu", "ion@email.com");
        readerRepo.save(reader);
        audit.log("add_reader");
        System.out.println("3. Cititor adaugat: " + reader);

        List<Book> allBooks = bookRepo.findAll();
        audit.log("list_books");
        System.out.println("4. Carti: " + allBooks);

        bookRepo.findById(book1.getId()).ifPresent(b -> System.out.println("5. Gasit: " + b));
        audit.log("find_book_by_id");

        book1.setTitle("100 de ani de singuratate - editie speciala");
        bookRepo.update(book1);
        audit.log("update_book");
        System.out.println("6. Carte actualizata: " + book1);

        long loanId = library.borrowBook(reader.getId(), book1.getId());
        audit.log("borrow_book");
        System.out.println("7. Imprumut creat: " + loanId);

        library.returnBook(loanId);
        audit.log("return_book");
        System.out.println("8. Carte returnata.");

        List<String> activeLoans = library.getActiveLoansWithDetails();
        audit.log("report_active_loans");
        System.out.println("9. Imprumuturi active: " + activeLoans);

        readerRepo.delete(reader.getId());
        audit.log("delete_reader");
        System.out.println("10. Cititor sters: " + reader.getId());
    }
}
