-- Benefits query 3 because it uses mentor year to see who exactly mentored in 2020 and indexes can help speed this process up 
CREATE INDEX mentYear ON Mentor(mentorYear); 

-- Benefits query 4 because it tries to see what alumnis donated more than 1k and indexes help make that process faster 
CREATE INDEX donated on Donor(amountDonated);

SELECT ment.sid FROM Mentee ment, Member memb WHERE ment.SID = memb.SID AND memb.graduationYear > 2026 AND ment.menteeYear < 2026; 

SELECT a.email FROM Alumni a WHERE a.companyName IS NOT NULL AND a.positionTitle IS NOT NULL; 

EXPLAIN ANALYZE 
SELECT m.sid FROM Mentor m WHERE m.mentorYear = 2020; 

EXPLAIN ANALYZE
SELECT d.email FROM Donor d WHERE d.amountDonated > 1000; 

SELECT bm.sid FROM boardMember bm, Mentor m WHERE m.sid = bm.sid;

SELECT bm.sid FROM boardMember bm, Member m WHERE bm.sid = m.sid AND m.joinDate < '01-01-2024'; 

SELECT d.email FROM Donor d ORDER BY d.amountDonated DESC; 

SELECT m.mentorSID FROM Mentee m GROUP BY m.mentorSID HAVING COUNT(m.sid) > 3 AND MIN(m.menteeYear) = 2022 AND MAX(m.menteeYear) = 2022;  

SELECT SUM(amountDonated) FROM Donor; 

SELECT DISTINCT sl.studentID FROM StudentLeads sl WHERE sl.studentID NOT IN (SELECT bm.sid FROM boardMember bm ); 
