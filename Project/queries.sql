-- Benefits query 1 because it uses the graduationYear to check if it is greater than 2026 and indexes can help speed up that process 
CREATE INDEX membGradYear ON Member(graduationYear); 

-- Benefits query 6 because it tries to compare what dates are earlier than 1/1/2024 and indexes help make that process faster 
CREATE INDEX memberjoinDate on Member(joinDate);


EXPLAIN ANALYZE 
SELECT ment.sid FROM Mentee ment, Member memb WHERE ment.SID = memb.SID AND memb.graduationYear > 2026 AND ment.menteeYear < 2026; 

SELECT a.email FROM Alumni a WHERE a.companyName IS NOT NULL AND a.positionTitle IS NOT NULL; 

SELECT m.sid FROM Mentor m WHERE m.mentorYear = 2020; 

SELECT d.email FROM Donor d WHERE d.amountDonated > 1000; 

SELECT bm.sid FROM boardMember bm, Mentor m WHERE m.sid = bm.sid;

EXPLAIN ANALYZE 
SELECT bm.sid FROM boardMember bm, Member m WHERE bm.sid = m.sid AND m.joinDate < '01-01-2024'; 

SELECT d.email FROM Donor d ORDER BY d.amountDonated DESC; 

SELECT m.mentorSID FROM Mentee m GROUP BY m.mentorSID HAVING COUNT(m.sid) > 3 AND MIN(m.menteeYear) = 2022 AND MAX(m.menteeYear) = 2022;  

SELECT SUM(amountDonated) FROM Donor; 

SELECT DISTINCT sl.studentID FROM StudentLeads sl WHERE sl.studentID NOT IN (SELECT bm.sid FROM boardMember bm ); 
