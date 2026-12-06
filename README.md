# Online-Bookstore
CS 157A group bookstore project

Diego Pérez (017188925)
Paco Xiao (017036981)
James Nguyen (017159883)

Project Overview: 
We designed an online bookstore system that can be used by both customers and staff members. In the system, the customers can search for and browse the selection of available books, place orders for books they want, and leave reviews for the books they have purchased. Moreover, in the system, the staff can manage the inventory of available books, add/update books, and manage customer information, such as their orders. The system is trying to make ordering books for people an easier process, keeping the bookstore data organized and inventory information up to date.     
  
Software Requirements:
- Java 25
- Maven
- SQLite JDBC Driver
- Web Browser

How to Run the Project: 
1. Open a terminal in the project folder and run: cd backend
2. On Windows, run: mvnw.cmd spring-boot:run
3. On Mac/Linux, run: ./mvnw spring-boot:run 
4. On a web browser, open: http://localhost:8080

Database Setup:
No manual database setup is needed, as bookstore.db is created automatically on the first run in the folder where the project is run. Moreover, if you want to reset the database, delete the bookstore.db file and run the system again.  

Sample Login Accounts:
- Customer Account:
  Email: customer@test.com
  Password: password
   
- Staff Account:
  Email: staff@test.com
  Password: password
