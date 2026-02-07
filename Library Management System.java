package hackathon;
import java.io.*;
import java.util.Scanner;

class Book{
	public String id;
	public String title;
	public String author;
	public boolean isIssued;
	
	public Book (String id, String title, String author, boolean isIssued)
	{
		this.id = id;
		this.title=title;
		this.author=author;
		this.isIssued=isIssued;
	}
	public String toString()
	{
		return id+","+title+","+author+","+isIssued;
	}
}

class Member
{
	private String memberId;
	private String name;
	
	public Member(String memberId, String name)
	{
		this.memberId=memberId;
		this.name=name;
	}
	public String toString()
	{
		return memberId+","+name;
	}
}

public class LibraryDemo {
	static Book books[]= new Book[100];
	static Member members[]= new Member[100];
	static long issuedDates[]= new long[100];
	static int bookCount=0;
	static int memberCount=0;
	
	static Scanner sc = new Scanner(System.in);
	static final int Maxdays=14;
	static final int fineperday = 5;
	
	public static void main(String[] args)
	{
		loadBooks();
		loadMembers();
		loadIssuedDates();
		
		while(true)
		{
			System.out.println("===== Library Menu =====\n");
			System.out.println("1. Register Member");
			System.out.println("2. Add Book");
			System.out.println("3. Issue Book");
			System.out.println("4. Return Book");
			System.out.println("5. Search Book");
			System.out.println("6. Exit");
			System.out.println("Enter choice: ");
			
			int choice = sc.nextInt();
			sc.nextLine();
			
			switch (choice)
			{
			case 1:
				registerMember();
				break;
			case 2:
				addBook();
				break;
			case 3:
				issueBook();
				break;
			case 4: 
				returnBook();
				break;
			case 5:
				searchBook();
				break;
			case 6:
				saveBooks();
				saveMembers();
				saveIssuedDates();
				System.out.println("Exiting... Data saved in file.");
				return;
				
			default: 
				System.out.println("Invalid choice.");
			}
		}
	}
	
	static void registerMember()
	{
		System.out.println("Enter ID: ");
		String id = sc.nextLine();
		System.out.println("Enter Name: ");
		String name = sc.nextLine();
		members[memberCount++] = new Member(id,name);
		System.out.println("Member registered to library.");
	}
	
	static void addBook()
	{
		System.out.println("Enter Book ID: ");
		String id= sc.nextLine();
		System.out.println("Enter Title: ");
		String title = sc.nextLine();
		System.out.println("Enter Author: ");
		String author = sc.nextLine();
		books[bookCount++]=new Book(id, title,author,false);
		System.out.println("Book added successfully.");
	}
	
	static void issueBook()
	{
		System.out.println("Enter book ID: ");
		String id = sc.nextLine();
		int i;
		for (i = 0 ;i<bookCount;i++)
		{
			if (books[i].id.equals(id) && !books[i].isIssued)
			{
				books[i].isIssued = true;
				issuedDates[i]=System.currentTimeMillis();
				System.out.println("Book issued. Due in "+Maxdays+" days.");
				return;
			}
		}
		System.out.println("Book not available in library.");
	}
	
	static void returnBook()
	{
		System.out.println("Enter Book ID:");
		String id = sc.nextLine();
		int i;
		for (i=0;i<bookCount;i++)
		{
			if (books[i].id.equals(id) && books[i].isIssued)
			{
				books[i].isIssued=false;
				long issueTime=issuedDates[i];
				issuedDates[i]=0;
				long days = (System.currentTimeMillis()-issueTime)/(1000*60*60*24);
				if (days>Maxdays)
				{
					int fine = (int) (days-Maxdays)*fineperday;
					System.out.println("Book returned. Fine: "+fine+" Rupees.");
				}
				else
				{
					System.out.println("Book returned. No fine.");
				}
				return;
			}
		}
		System.out.println("Book not found or not issued.");
	}
	
	static void searchBook()
	{
		System.out.print("Enter keyword: ");
        String keyword = sc.nextLine().toLowerCase();
        for (int i = 0; i < bookCount; i++) {
            Book b = books[i];
            if (b.id.toLowerCase().contains(keyword) ||
                b.title.toLowerCase().contains(keyword) ||
                b.author.toLowerCase().contains(keyword)) 
            {
            	System.out.println(b.id+"-"+b.title+" by "+b.author+(b.isIssued ? "[Issued]" : "[Available]"));
            }
        }
	}
	
	static void loadBooks()
	{
		try (FileReader fr = new FileReader("books.txt");
			Scanner fileScanner = new Scanner(fr))
		{
		 while (fileScanner.hasNextLine())
		 {
			 String parts[]= fileScanner.nextLine().split(",");
			 books[bookCount++]=new Book(parts[0], parts[1],parts[2],Boolean.parseBoolean(parts[3])); // parseBoolean is used to check whether the next part is a boolean word or not.
		 }
		} 
		catch(Exception e)
		{
			System.out.println("No books file found");
		}
	}
	
	static void saveBooks()
	{
		try (FileWriter fw = new FileWriter("books.txt"))
		{
			int i;
			for (i=0;i<bookCount;i++)
			{
				fw.write(books[i].toString()+"\n");
			}
		}
		catch (Exception e)
		{
			System.out.println("Error saving books");
		}
	}
	
	static void loadMembers()
	{
		try (FileReader fr = new FileReader("members.txt"); Scanner fileScanner = new Scanner(fr))
		{
			while (fileScanner.hasNextLine())
			{
				String parts[]= fileScanner.nextLine().split(",");
				members[memberCount++]= new Member(parts[0], parts[1]);
			}
		}
		catch (Exception e)
		{
			System.out.println("No member file found");
		}
	}
	
	static void saveMembers()
	{
		try (FileWriter fw = new FileWriter("members.txt"))
		{
			int i;
			for (i = 0 ; i<memberCount;i++)
			{
				fw.write(members[i].toString()+"\n");
			}
		}
		catch (Exception e)
		{
			System.out.println("Error saving members, check properly.");
		}
	}
	
	static void loadIssuedDates()
	{
		try (FileInputStream fis = new FileInputStream("issued.dat"); 
				ObjectInputStream ois = new ObjectInputStream(fis))
		{
			long saveddates[]= (long[]) ois.readObject();
			int i;
			for (i=0;i<saveddates.length && i<issuedDates.length; i++)
			{
				issuedDates[i] = saveddates[i];
			}
		}
		catch(Exception e) 
		{
			System.out.println("Error checking the location of file.");
		}
	}
	
	static void saveIssuedDates()
	{
		try (FileOutputStream fos = new FileOutputStream("issued.dat");
	             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
	            oos.writeObject(issuedDates);
	        } catch (Exception e) {
	            System.out.println("Error saving issued dates.");
	        }
	}

}
