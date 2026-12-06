/*
 * Template JAVA User Interface
 * =============================
 *
 * Database Management Systems
 * Department of Computer Science &amp; Engineering
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 *
 */


import java.sql.PreparedStatement;
import java.sql.Types;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.PreparedStatement;
/**
 * This class defines a simple embedded SQL utility class that is designed to
 * work with PostgreSQL JDBC drivers.
 *
 */
public class EmbeddedSQL {

   // reference to physical database connection.
   private Connection _connection = null;

   // handling the keyboard inputs through a BufferedReader
   // This variable can be global for convenience.
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   /**
    * Creates a new instance of EmbeddedSQL
    *
    * @param hostname the MySQL or PostgreSQL server hostname
    * @param database the name of the database
    * @param username the user name used to login to the database
    * @param password the user login password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public Connection getConnection() {
    return this._connection;
   }
   public EmbeddedSQL (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         // constructs the connection URL
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         // obtain a physical connection
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }//end catch
   }//end EmbeddedSQL

   /**
    * Method to execute an update SQL statement.  Update SQL instructions
    * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
    *
    * @param sql the input SQL string
    * @throws java.sql.SQLException when update failed
    */
   public void executeUpdate (String sql) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the update instruction
      stmt.executeUpdate (sql);

      // close the instruction
      stmt.close ();
   }//end executeUpdate

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and outputs the results to
    * standard out.
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int executeQuery (String query) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the query instruction
      ResultSet rs = stmt.executeQuery (query);

      /*
       ** obtains the metadata object for the returned result set.  The metadata
       ** contains row and column info.
       */
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      // iterates through the result set and output them to standard out.
      boolean outputHeader = true;
      while (rs.next()){
	 if(outputHeader){
	    for(int i = 1; i <= numCol; i++){
		System.out.print(rsmd.getColumnName(i) + "\t");
	    }
	    System.out.println();
	    outputHeader = false;
	 }
         for (int i=1; i<=numCol; ++i)
            System.out.print (rs.getString (i) + "\t");
         System.out.println ();
         ++rowCount;
      }//end while
      stmt.close ();
      return rowCount;
   }//end executeQuery

   /**
    * Method to close the physical connection if it is open.
    */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }//end if
      }catch (SQLException e){
         // ignored.
      }//end try
   }//end cleanup

   /**
    * The main execution method
    *
    * @param args the command line arguments this inclues the <mysql|pgsql> <login file>
    */
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            EmbeddedSQL.class.getName () +
            " <dbname> <port> <user>");
         return;
      }//end if
      
      Greeting();
      EmbeddedSQL esql = null;
      try{
         // use postgres JDBC driver.
         Class.forName ("org.postgresql.Driver").newInstance ();
         // instantiate the EmbeddedSQL object and creates a physical
         // connection.
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new EmbeddedSQL (dbname, dbport, user, "");

         boolean keepon = true;
         while(keepon) {
            // These are sample SQL statements
            System.out.println("MAIN MENU");
            System.out.println("---------");
            System.out.println("1. Selection of queries we offer.");
            System.out.println("2. Insert Member");
            System.out.println("3. Delete");
            System.out.println("4. Update Member Information");
            System.out.println("5. Search");
            System.out.println("6. Insert Advisor");
            System.out.println("7. Create Project");
            System.out.println("8. < EXIT");
            
            
           
           
            switch (readChoice()){
               case 0: break;
               case 1: QueryMenu(esql); break;   
               case 2: InsertMember(esql); break;
               case 3: Delete(esql); break; 
               case 4: UpdateMemberInfo(esql); break;
               case 5: Search(esql); break;
               case 6: InsertAdvisor(esql); break;
               case 7: CreateProjectTeam(esql); break;
               case 8: keepon = false; break;
               default : System.out.println("Unrecognized choice!"); break;
            }//end switch
         }//end while
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         // make sure to cleanup the created table and close the connection.
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }//end if
         }catch (Exception e) {
            // ignored.
         }//end try
      }//end try
   }//end main
   
   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "              User Interface      	               \n" +
         "*******************************************************\n");
   }//end Greeting

   /*
    * Reads the users choice given from the keyboard
    * @int
    **/
   public static int readChoice() {
      int input;
      // returns only if a correct value is given.
      do {
         System.out.print("Please make your choice: ");
         try { // read the integer, parse it and break.
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }//end try
      }while (true);
      return input;
   }//end readChoice

   /*
   public static void QueryExample(EmbeddedSQL esql){
      try{
         String query = "SELECT * FROM Catalog WHERE cost < ";
         System.out.print("\tEnter cost: $");
         String input = in.readLine();
         query += input;

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end QueryExample
   */

   public static void QueryMenu(EmbeddedSQL esql){
      boolean inMenu = true; 

      while(inMenu) {
            System.out.println("QUERY MENU");
            System.out.println("---------");
            System.out.println("1. A query that asks for past mentees that have not graduated yet.");
            System.out.println("2. A query that asks for alumni in the workforce.");
            System.out.println("3. A query that asks for mentors who have been mentoring in 2020.");
            System.out.println("4. A query that asks for past donors that have donated more than 1k in total.");
            System.out.println("5. A query that asks for board members that are mentors.");
            System.out.println("6. A query that asks for board members that joined the club before 2024.");
            System.out.println("7. A query that lists the donors that have donated the most to the donors that have donated the least.");
            System.out.println("8. A query that asks for mentors that have more than 3 mentees and mentees are strictly mentored in 2022.");
            System.out.println("9. A query that asks for the total amount donated across all donors.");
            System.out.println("10. A query that asks for students leads that are not a board member. ");
            System.out.println("11. > Go back to main menu");

            switch (readChoice()){
               case 0: break;
               case 1: Query1(esql); break;
               case 2: Query2(esql); break;
               case 3: Query3(esql); break;
               case 4: Query4(esql); break;
               case 5: Query5(esql); break;
               case 6: Query6(esql); break;
               case 7: Query7(esql); break; 
               case 8: Query8(esql); break; 
               case 9: Query9(esql); break; 
               case 10: Query10(esql); break;
               case 11: inMenu = false; break; 
               default : System.out.println("Unrecognized choice!"); break;
            }
      }
   }//end QueryMenu

   public static void Query1(EmbeddedSQL esql){
      try{
         String query = "EXPLAIN ANALYZE SELECT ment.sid FROM Mentee ment, Member memb WHERE ment.SID = memb.SID AND memb.graduationYear > 2026 AND ment.menteeYear < 2026;";

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end Query1

   public static void Query2(EmbeddedSQL esql){
      try{
         String query = "SELECT a.email FROM Alumni a WHERE a.companyName IS NOT NULL AND a.positionTitle IS NOT NULL; ";

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end Query2

   public static void Query3(EmbeddedSQL esql){
      try{
         String query = "SELECT a.email FROM Alumni a WHERE a.companyName IS NOT NULL AND a.positionTitle IS NOT NULL;";
         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end Query3
   
   
   public static void Query4(EmbeddedSQL esql){
      try{
         String query = "SELECT d.email FROM Donor d WHERE d.amountDonated > 1000;";
         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end Query4

   public static void Query5(EmbeddedSQL esql){
      try{
         String query = "SELECT bm.sid FROM boardMember bm, Mentor m WHERE m.sid = bm.sid;";
         System.out.print("\tEnter cost: $");
         String input = in.readLine();
         query += input;

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }//end Query5
   }

   public static void Query6(EmbeddedSQL esql){
      try{
         String query = "EXPLAIN ANALYZE SELECT bm.sid FROM boardMember bm, Member m WHERE bm.sid = m.sid AND m.joinDate < '01-01-2024';";
         System.out.print("\tEnter cost: $");
         String input = in.readLine();
         query += input;

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }//end Query5
   }

   public static void Query7(EmbeddedSQL esql){
      try{
         String query = "SELECT d.email FROM Donor d ORDER BY d.amountDonated DESC;";
         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }

   public static void Query8(EmbeddedSQL esql){
      try{
         String query = "SELECT m.mentorSID FROM Mentee m GROUP BY m.mentorSID HAVING COUNT(m.sid) > 3 AND MIN(m.menteeYear) = 2022 AND MAX(m.menteeYear) = 2022;";
         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }

   public static void Query9(EmbeddedSQL esql){
      try{
         String query = "SELECT SUM(amountDonated) FROM Donor; ";
         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }

   public static void Query10(EmbeddedSQL esql){
      try{
         String query = "SELECT DISTINCT sl.studentID FROM StudentLeads sl WHERE sl.studentID NOT IN (SELECT bm.sid FROM boardMember bm );";
         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }
   
   public static void Delete(EmbeddedSQL esql){
      try{
      System.out.println("Choose a table to delete from:\n" +
         " 1. Member\n 2. Faculty Advisor\n 3. Alumni\n" +
         " 4. Board Member\n 5. Mentor\n 6. Mentee\n" +
         " 7. Donor\n 8. Project Team");
      String table, column, prompt;
      boolean numeric = true;
      switch (readChoice()){
         case 1: table = "Member";         column = "sid";       prompt = "SID"; break;
         case 2: table = "FacultyAdvisor"; column = "pid";       prompt = "PID"; break;
         case 3: table = "Alumni";         column = "formerSID"; prompt = "former SID"; break;
         case 4: table = "boardMember";    column = "SID";       prompt = "SID"; break;
         case 5: table = "Mentor";         column = "SID";       prompt = "SID"; break;
         case 6: table = "Mentee";         column = "SID";       prompt = "SID"; break;
         case 7: table = "Donor";          column = "email";     prompt = "email"; numeric = false; break;
         case 8: table = "ProjectTeam";    column = "projID";    prompt = "project ID"; break;
         default: System.out.println("Unrecognized choice!"); return;
      }

      System.out.print("What is their " + prompt + "? ");
      String key = in.readLine().trim();
      if (key.isEmpty()) {
         System.out.println("Error, input cannot be empty!");
         return;
      }


      String sql = "DELETE FROM " + table + " WHERE " + column + " = ?";
      try (PreparedStatement ps = esql.getConnection().prepareStatement(sql)) {
         if (numeric) ps.setLong(1, Long.parseLong(key));
         else         ps.setString(1, key);

         int deleted = ps.executeUpdate();
         if (deleted == 0) System.out.println("No record found with that " + prompt + ".");
         else              System.out.println("Deleted!");
      }

    } catch (NumberFormatException e) {
        System.err.println("That ID must be a number.");
    } catch (SQLException e) {
        if ("23503".equals(e.getSQLState()))
            System.err.println("Cannot delete: other records still reference this one. Remove those first.");
        else
            handleSQLException(e, "delete the record");
    } catch (Exception e) {
        System.err.println("Unexpected error: " + e.getMessage());
    }
   }   
   

  
   public static void Search(EmbeddedSQL esql){
      try{
      System.out.println("Choose a table to search through:\n" +
         " 1. Member\n 2. Faculty Advisor\n 3. Alumni\n" +
         " 4. Board Member\n 5. Mentor\n 6. Mentee\n" +
         " 7. Donor\n 8. Project Team");
      String table, column, prompt;
      boolean numeric = true;
      switch (readChoice()){
         case 1: table = "Member";         column = "sid";       prompt = "SID"; break;
         case 2: table = "FacultyAdvisor"; column = "pid";       prompt = "PID"; break;
         case 3: table = "Alumni";         column = "formerSID"; prompt = "former SID"; break;
         case 4: table = "boardMember";    column = "SID";       prompt = "SID"; break;
         case 5: table = "Mentor";         column = "SID";       prompt = "SID"; break;
         case 6: table = "Mentee";         column = "SID";       prompt = "SID"; break;
         case 7: table = "Donor";          column = "email";     prompt = "email";     numeric = false; break;
         case 8: table = "ProjectTeam";    column = "projID";    prompt = "project ID"; break;
         default: System.out.println("Unrecognized choice!"); return;
      }

      System.out.print("What is their " + prompt + "? ");
      String key = in.readLine().trim();

      if (key.isEmpty()) {
         System.out.println("Error, input cannot be empty!");
         return;
      }

      String sql = "SELECT * FROM " + table + " WHERE " + column + " = ?";
      try (PreparedStatement ps = esql.getConnection().prepareStatement(sql)) {
         if (numeric) ps.setLong(1, Long.parseLong(key));
         else         ps.setString(1, key);

         try (ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            int rows = 0;
            while (rs.next()) {
                  if (rows == 0) {
                     for (int i = 1; i <= cols; i++) System.out.print(md.getColumnName(i) + "\t");
                     System.out.println();
                  }
                  for (int i = 1; i <= cols; i++) System.out.print(rs.getString(i) + "\t");
                  System.out.println();
                  rows++;
            }
            System.out.println(rows == 0 ? "Found nothing!" : "Found em! total rows: " + rows);
         }
      }
      }catch (NumberFormatException e) {
         System.err.println("That ID must be a number.");
      }catch (SQLException e) {
         handleSQLException(e, "search for the record");
      }catch (Exception e) {
         System.err.println("Unexpected error: " + e.getMessage());
      }
   
   }
   
   public static void InsertMember(EmbeddedSQL esql){
      try{
      System.out.println("Give me their SID, email, name, graduation year, major, minor, and join date?");

      System.out.print("What is their SID? ");
      long sid = Long.parseLong(in.readLine().trim());
      System.out.print("What is their email? ");
      String email = in.readLine().trim();
      System.out.print("What is their name? ");
      String name = in.readLine().trim();
      System.out.print("What is their graduation year? ");
      int graduationYear = Integer.parseInt(in.readLine().trim());
      System.out.print("What is their major? ");
      String major = in.readLine().trim();
      System.out.print("What is their minor (optional)? ");
      String minor = in.readLine().trim();
      System.out.print("What is their join date?");
      String joinDate = in.readLine().trim();
      
      String query = "INSERT INTO Member (sid, email, name, graduationYear, major, minor, joinDate) VALUES (?, ?, ?, ?, ?, ?, ?);";
      
      PreparedStatement sqlcode = esql._connection.prepareStatement(query); 

      sqlcode.setLong(1,sid); 
      sqlcode.setString(2,email); 
      sqlcode.setString(3, name);
      sqlcode.setInt(4, graduationYear);
      sqlcode.setString(5, major);

      if (minor.isEmpty()) {
         sqlcode.setNull(6, Types.CHAR);
      } else {
         sqlcode.setString(6, minor);
      }

      sqlcode.setDate(7, Date.valueOf(joinDate));

      int rowCount = sqlcode.executeUpdate(); 

      sqlcode.close();

      }catch(Exception e) {
         System.err.println ("Error with inserting member" + e.getMessage());
      }
   }

     public static void CreateProjectTeam(EmbeddedSQL esql){
      try{
      System.out.println("Congrats on starting a new project, please enter the following information!");

      System.out.print("What is the project ID?");
      long projID= Long.parseLong(in.readLine().trim());
      System.out.print("What is the project Name?");
      String projName = in.readLine().trim();
      System.out.print("What is the required faculty advisor's PID? ");
      Long ProfAdvisorID = Long.parseLong(in.readLine().trim());
      System.out.print("(Optional) What is the industry advisors email? ");
      String industryAdvisorEmail = in.readLine().trim();
      String query = "INSERT INTO ProjectTeam (projID, projName, ProfAdvisorID, industryAdvisorEmail) VALUES (?, ?, ?, ?);";
      
      PreparedStatement sqlcode = esql._connection.prepareStatement(query); 

      sqlcode.setLong(1,projID); 
      sqlcode.setString(2,projName); 
      sqlcode.setLong(3, ProfAdvisorID);

      if (industryAdvisorEmail.isEmpty()) {
         sqlcode.setNull(4, Types.CHAR);
      } else {
         sqlcode.setString(4, industryAdvisorEmail);
      }


      int rowCount = sqlcode.executeUpdate(); 
      System.out.println("Project created!");
      sqlcode.close();

      }catch(Exception e) {
         System.err.println ("Error with creating project" + e.getMessage());
      }
   }


public static void InsertAdvisor(EmbeddedSQL esql){ 
      try{
      System.out.println("Do you wish to add a Faculty Advisor (1) or an Industry Advisor (2)?");
      int input = readChoice();

      if (input == 1){
         System.out.print("What is their PID? ");
         long pid = Long.parseLong(in.readLine().trim());
         System.out.print("What is their email? ");
         String email = in.readLine().trim();
         System.out.print("What is their name? ");
         String name = in.readLine().trim();
         System.out.print("What is their department? ");
         String department = in.readLine().trim();
         System.out.print("What is their phone number? ");
         String phoneNumber = in.readLine().trim().replaceAll("[^0-9]", "");

         String query = "INSERT INTO FacultyAdvisor (pid, email, name, department, phoneNumber) VALUES (?, ?, ?, ?, ?);";
      
         PreparedStatement sqlcode = esql._connection.prepareStatement(query); 

         sqlcode.setLong(1, pid);
         sqlcode.setString(2,email); 
         sqlcode.setString(3, name);
         sqlcode.setString(4, department);
         if (phoneNumber.isEmpty()) {
            sqlcode.setNull(5, Types.NUMERIC);
         } else {
            sqlcode.setLong(5, Long.parseLong(phoneNumber));
         }
         
         int rowCount = sqlcode.executeUpdate(); 
         System.out.println("Added faculty advisor!");

         sqlcode.close();
      }
      else if (input == 2){
         System.out.print("What is their email? ");
         String email = in.readLine().trim();
         System.out.print("What is their name? ");
         String name = in.readLine().trim();
         System.out.print("What is their company name? ");
         String companyName = in.readLine().trim();
         System.out.print("What is their position title? ");
         String positionTitle = in.readLine().trim();
         System.out.print("What is their phone number? ");
         String phoneNumber = in.readLine().trim().replaceAll("[^0-9]", "");

         String query = "INSERT INTO industryAdvisor (email, name, companyName, positionTitle, phoneNumber) VALUES (?, ?, ?, ?, ?);";
      
         PreparedStatement sqlcode = esql._connection.prepareStatement(query); 

   
         sqlcode.setString(1,email); 
         sqlcode.setString(2, name);
         sqlcode.setString(3, companyName);
         sqlcode.setString(4, positionTitle);
         if (phoneNumber.isEmpty()) {
            sqlcode.setNull(5, Types.NUMERIC);
         } else {
            sqlcode.setLong(5, Long.parseLong(phoneNumber));
         }

         int rowCount = sqlcode.executeUpdate(); 
         System.out.println("Added industry advisor!");
         sqlcode.close();
      }
      else{
         System.out.println("Invalid advisor choice.");
         return;
      }


      }catch(Exception e) {
         System.err.println ("Error with inserting advisor" + e.getMessage());
      }
   }

//used claude for help implementing prepared statements + w/ help checking 
//current year and updating alum status
   public static void UpdateMemberInfo(EmbeddedSQL esql){
      try {
         System.out.println("Please provide the SID of the member you wish to update.");
         long sid = Long.parseLong(in.readLine().trim());
         String checkSql = "SELECT 1 FROM Member WHERE SID = ?";
         try (PreparedStatement check = esql.getConnection().prepareStatement(checkSql)) {
            check.setLong(1, sid);  
            try (ResultSet rs = check.executeQuery()) {
                  if (!rs.next()) {
                     System.out.println("I am sorry, this member does not exist!");
                     return;
                  }
            }
         }
   
         System.out.println("Please select which variable you wish to update. \n 1: Name, \n 2: Graduation Year, \n 3: Major, \n 4: Minor");
         String column;
         String prompt;
         boolean isInt = false;

         switch (readChoice()){
            case 1: column = "name";                 prompt = "Name"; break;
            case 2: column = "graduationYear";       prompt = "Graduation Year"; isInt = true; break;
            case 3: column = "major";                prompt = "Major"; break;
            case 4: column = "minor";                prompt = "Minor"; break;
            default: System.out.println("Unrecognized choice!"); return;
         }

        System.out.print("What is their new " + prompt + "? ");
        String newValue = in.readLine().trim();

        String updateSql = "UPDATE Member SET " + column + " = ? WHERE SID = ?";
        try (PreparedStatement update = esql.getConnection().prepareStatement(updateSql)) {
            if (isInt) {
                update.setInt(1, Integer.parseInt(newValue));
            } else {
                update.setString(1, newValue);
            }
            update.setLong(2, sid);

            int rowsUpdated = update.executeUpdate();
            System.out.println(rowsUpdated + " row(s) updated.");
        }

        //if graduated, add to alumni
        int gradYear = 0;
        String major = null, minor = null, name = null;

        String selectSql = "SELECT name, graduationYear, major, minor FROM Member WHERE SID = ?";
        try (PreparedStatement sel = esql.getConnection().prepareStatement(selectSql)) {
            sel.setLong(1, sid);
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) {
                    name = rs.getString("name");
                    gradYear = rs.getInt("graduationYear");
                    major = rs.getString("major");
                    minor = rs.getString("minor");
                }
            }
        }

        int currentYear = java.time.Year.now().getValue();

        String insertSql =
            "INSERT INTO Alumni (formerSID, name, graduationYear, email) " +
            "SELECT sid, name, graduationYear, email FROM Member " +
            "WHERE sid = ? AND graduationYear < ? " +
            "AND NOT EXISTS (SELECT 1 FROM Alumni WHERE formerSID = ?)";

        try (PreparedStatement ins = esql.getConnection().prepareStatement(insertSql)) {
            ins.setLong(1, sid);
            ins.setInt(2, currentYear);
            ins.setLong(3, sid);
            if (ins.executeUpdate() > 0) {
                System.out.println("Member has graduated, so they were added to Alumni.");
            }
        }

   } catch (NumberFormatException e) {
        System.err.println("That value must be a number.");
   } catch (Exception e) {
        System.err.println(e.getMessage());
   }
}

//used claude for designing helper function for sql exceptions
public static void handleSQLException(SQLException e, String action) {
    String state = e.getSQLState();
    if ("23505".equals(state))      System.err.println("Could not " + action + ": a record with that unique value already exists.");
    else if ("23503".equals(state)) System.err.println("Could not " + action + ": it refers to a record that doesn't exist, or other records still depend on it.");
    else if ("23502".equals(state)) System.err.println("Could not " + action + ": a required field was empty.");
    else if ("23514".equals(state)) System.err.println("Could not " + action + ": a value is outside the allowed range.");
    else                            System.err.println("Database error while trying to " + action + ": " + e.getMessage());
}
}



