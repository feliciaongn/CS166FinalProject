Clone the repository using this link (https://github.com/feliciaongn/CS166FinalProject.git) into your terminal that is logged into the CS166 server. Then run the following commands into your terminal. 

cd Project

source startPostgreSQL.sh

source createPostgreDB.sh

cs166_psql $USER'_Project_DB' < schema.sql

cs166_psql $USER'_Project_DB' < data.txt

cs166_psql $USER'_Project_DB' < largeData.txt

source compile.sh


Voilà! The application is running!

When done using the application, run "source stopPostgreSQL.sh" into your terminal.
