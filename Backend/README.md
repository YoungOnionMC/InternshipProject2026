# download postgres v18 (latest)
docker pull postgres:18
# pick a good --name, you'll refer to postgres with it later
# you can leave POSTGRESS_PASSWORD as something dumb here, you'll need it elsewhere
# -p 5432:5432 says to use those ports to connect to postgres
# -d means run in background
# postgres at the end means use that container 
docker run --name mypostgres -e POSTGRES_PASSWORD=my_27_postGRES! -p 5432:5432 -d postgres -v "O:\Dev\Internship\Database":/var/lib/postgresql/data