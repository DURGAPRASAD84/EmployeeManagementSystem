package IntershipProjects;

public class BookDetails {

	private String bookId;
	private String bookTitle;
	private String bookAuthor;
	
	public BookDetails(String bookId, String bookTitle, String bookAuthor) {
		
		this.bookId=bookId;
		this.bookTitle=bookTitle;
		this.bookAuthor=bookAuthor;
		
	}
	
	public String getBookId() {
		return bookId;
	}
	public String getBookTitle() {
		return bookTitle;
	}
	public String getBookAuthor() {
		return bookAuthor;
	}
}
