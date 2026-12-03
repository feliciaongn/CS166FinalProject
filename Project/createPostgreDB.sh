#! /bin/bash
echo "creating db named ... "$USER"_Project_DB"
createdb -h localhost -p $PGPORT $USER"_Project_DB"
pg_ctl status


