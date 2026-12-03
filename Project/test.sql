
--good insert for member
INSERT INTO Member VALUES (862472547, 'awill235@ucr.edu', 'Ava Williams', 2027, 'Computer Science', NULL, '10-01-2025');

-- bad insert for member
INSERT INTO Member VALUES (8624725473393993939393, 'awill235@ucr.eduuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuu', 'Ava Williams', 2067, 'Computer Science', NULL, '10-01-1942');

-- bad insert for faculty advisor, stesting not null constraint for email
INSERT INTO Member VALUES (123456789, NULL , 'Jane Smith', 'Writing', 5914218444);

--bad insert bc trying to insert a value with a duplicate primary key
INSERT INTO Member VALUES (862472547, 'wwill001@ucr.edu', 'William Williams', 2027, 'Computer Engineering', NULL, '10-01-2025');
