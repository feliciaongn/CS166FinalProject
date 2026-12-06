DROP TABLE IF EXISTS StudentLeads CASCADE;
DROP TABLE IF EXISTS Mentee CASCADE;
DROP TABLE IF EXISTS Mentor CASCADE;
DROP TABLE IF EXISTS Donor CASCADE;
DROP TABLE IF EXISTS Alumni CASCADE;
DROP TABLE IF EXISTS boardMember CASCADE;
DROP TABLE IF EXISTS ProjectTeam CASCADE;
DROP TABLE IF EXISTS FacultyAdvisor CASCADE;
DROP TABLE IF EXISTS industryAdvisor CASCADE;
DROP TABLE IF EXISTS Member CASCADE;

CREATE TABLE Member(
    sid NUMERIC(9,0) PRIMARY KEY,
    email CHAR(30) NOT NULL UNIQUE,
    name CHAR(30) NOT NULL,
    graduationYear NUMERIC(4,0) NOT NULL CHECK (graduationYear BETWEEN 1954 AND 2030),
    major CHAR(30) NOT NULL,
    minor CHAR(30),
    joinDate DATE NOT NULL
);

CREATE TABLE Alumni (
    formerSID NUMERIC(9,0) NOT NULL UNIQUE,
    name CHAR(30) NOT NULL, 
    graduationYear NUMERIC(4,0) NOT NULL CHECK (graduationYear BETWEEN 1954 AND 2030),
    companyName CHAR(30),
    positionTitle CHAR(30),
    email CHAR(30) PRIMARY KEY, 
    phoneNumber NUMERIC(10,0) UNIQUE,
    FOREIGN KEY(formerSID) REFERENCES member(sid)
);

CREATE TABLE FacultyAdvisor(
    pid NUMERIC(9,0) PRIMARY KEY,
    email CHAR(30) NOT NULL UNIQUE,
    name CHAR(30) NOT NULL,
    department CHAR(30) NOT NULL,
    phoneNumber NUMERIC(10,0) UNIQUE
);

CREATE TABLE industryAdvisor(
    email CHAR(30) PRIMARY KEY,
    name CHAR(30) NOT NULL,
    companyName CHAR(30) NOT NULL,
    positionTitle CHAR(30) NOT NULL,
    phoneNumber NUMERIC(10,0) UNIQUE
);


CREATE TABLE ProjectTeam (
    projID NUMERIC(9,0) PRIMARY KEY,
    projName CHAR(30) NOT NULL UNIQUE,
    ProfAdvisorID NUMERIC(9,0) NOT NULL,
    industryAdvisorEmail CHAR(30),
    FOREIGN KEY(ProfAdvisorID) REFERENCES FacultyAdvisor(pid),
    FOREIGN KEY(industryAdvisorEmail) REFERENCES industryAdvisor(email)
);

CREATE TABLE StudentLeads(
    projectID NUMERIC(9,0),
    studentID NUMERIC(9,0),
    PRIMARY KEY(projectID, studentID),
    FOREIGN KEY(studentID) REFERENCES Member(sid),
    FOREIGN KEY(projectID) REFERENCES ProjectTeam(projID)
);

CREATE TABLE boardMember(
    SID NUMERIC(9,0) NOT NULL UNIQUE,
    boardPosition CHAR(30) NOT NULL,
    PRIMARY KEY(SID, boardPosition),
    FOREIGN KEY(SID) REFERENCES Member(sid) ON DELETE CASCADE
);


CREATE TABLE Donor(
    name CHAR(30) NOT NULL,
    amountDonated INT NOT NULL,
    email CHAR(30) PRIMARY KEY,
    phoneNumber NUMERIC(10,0) UNIQUE,
    alumniSID NUMERIC(9,0) UNIQUE, 
    FOREIGN KEY (alumniSID) REFERENCES Alumni(formerSID)
);

CREATE TABLE Mentor(
    SID NUMERIC(9,0) PRIMARY KEY,
    mentorYear NUMERIC(4,0) NOT NULL CHECK (mentorYear BETWEEN 1954 AND 2026),
    FOREIGN KEY (SID) REFERENCES Member(sid) ON DELETE CASCADE 
);

CREATE TABLE Mentee( 
    SID NUMERIC(9,0) PRIMARY KEY,
    menteeYear NUMERIC(4,0) NOT NULL CHECK (menteeYear BETWEEN 1954 AND 2026),
    mentorSID NUMERIC(9,0) NOT NULL,
    FOREIGN KEY (SID) REFERENCES Member(sid),
    FOREIGN KEY (mentorSID) REFERENCES Mentor(SID) ON DELETE CASCADE,
    CHECK (SID <> mentorSID) 
);

-- Benefits query 3 because it uses mentor year to see who exactly mentored in 2020 and indexes can help speed this process up 
CREATE INDEX mentYear ON Mentor(mentorYear); 

-- Benefits query 4 because it tries to see what alumnis donated more than 1k and indexes help make that process faster 
CREATE INDEX donated on Donor(amountDonated);
