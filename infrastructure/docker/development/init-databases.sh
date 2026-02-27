#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
    CREATE DATABASE saas_auto_auth;
    CREATE DATABASE saas_auto_inventory;
    CREATE DATABASE saas_auto_financial;
    CREATE DATABASE saas_auto_lead;
EOSQL
