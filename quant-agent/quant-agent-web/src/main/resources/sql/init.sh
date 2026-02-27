#!/bin/bash
mysql -u root -pTest@1234 -e "DROP DATABASE IF EXISTS quant_agent;"
mysql -u root -pTest@1234 -e "CREATE DATABASE quant_agent DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -u root -pTest@1234 --default-character-set=utf8mb4 quant_agent < /tmp/schema.sql
mysql -u root -pTest@1234 --default-character-set=utf8mb4 quant_agent < /tmp/data.sql
