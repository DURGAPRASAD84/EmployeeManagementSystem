package IntershipProjects;

import java.util.ArrayList;
import java.util.Scanner;

public class LibraryManagementSystem {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<BookDetails> book = new ArrayList<BookDetails>();
        ArrayList<MemberDetails> member = new ArrayList<MemberDetails>();

        book.add(new BookDetails("B101", "Java Programming", "James Gosling"));
        book.add(new BookDetails("B102", "Python", "Guido Van Rossum"));
        book.add(new BookDetails("B103", "Ramayanam", "Valmiki"));

        member.add(new MemberDetails(1, "Durga Prasad"));
        member.add(new MemberDetails(2, "Arjun"));

        System.out.println("Enter ID or Title or Author:");
        String required = sc.nextLine();
        
        boolean found=false;
        for (BookDetails b : book) {
        	if (required.equalsIgnoreCase(b.getBookId()) || required.equalsIgnoreCase(b.getBookTitle()) || required.equalsIgnoreCase(b.getBookAuthor())) {
				System.out.println("Book ID: "+ b.getBookId());
				System.out.println("Book ID: "+ b.getBookTitle());
				System.out.println("Book ID: "+ b.getBookAuthor());
				found=true;
			}
		}
        if (!found) {
			System.out.println("No Matching Book Found");
		}
    }
}
