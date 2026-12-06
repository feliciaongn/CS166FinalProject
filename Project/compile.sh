#!/bin/sh
export CLASSPATH=$CLASSPATH:$PWD/pg73jdbc3.jar
javac EmbeddedSQL.java
java EmbeddedSQL $USER"_Project_DB" $PGPORT $USER


