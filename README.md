# Local Project setup

## Database

- copy MarketPlaceDB.sql to home directory

```bash
% mysql -u root -p;

mysql> create database MarketPlaceDB;

mysql> use MarketPlaceDB;

mysql> source ./MarketPlaceDB.sql;

mysql> quit;
```

- Configure database with wildfly

## File Storage

### Create DocRoot directories
inside of ~/DocRoot create a directory called MarketPlaceStorage

Within MarketPlaceStorage create 2 directories called FileStorage and PhotoStorage

Copy defaultUserPhoto.png from another storage system into PhotoStorage

Copy defaultListingPhoto.jpg from another storage system into FileStorage

### Start Wildfly and Enter JBoss CLI

#### Mac:
```bash
cd /Applications/wildfly/bin
./standalone.sh
```
In another terminal run:
```bash
cd /Applications/wildfly/bin
./jboss-cli.sh -c
```

#### Windows:
```bash
cd 'C:\Program Files\wildfly\bin\'
.\standalone.bat
```
In another terminal run:
```bash
cd 'C:\Program Files\wildfly\bin\'
.\jboss-cli.bat -c
```

### Configure Wildfly Undertow Subsystem
Note: Replace /Users/adp with your directory before pasting
```bash
[standalone@localhost:9990 /] /subsystem=undertow/configuration=handler/file=MPPhotosDirHandler/:add(cache-buffer-size=1024,cache-buffers=1024,directory-listing=false,follow-symlink=true,path=/Users/adp/DocRoot/MarketPlaceStorage/PhotoStorage/)

[standalone@localhost:9990 /] /subsystem=undertow/server=default-server/host=default-host/location=\/mpphotos/:add(handler=MPPhotosDirHandler)

[standalone@localhost:9990 /]
/subsystem=undertow/configuration=handler/file=MPFilesDirHandler/:add(cache-buffer-size=1024,cache-buffers=1024,directory-listing=false,follow-symlink=true,path=/Users/adp/DocRoot/MarketPlaceStorage/FileStorage/)

[standalone@localhost:9990 /] /subsystem=undertow/server=default-server/host=default-host/location=\/mpfiles/:add(handler=MPFilesDirHandler)

[standalone@localhost:9990 /] :reload

[standalone@localhost:9990 /] exit
```

## Set Up Project in IntelliJ

```bash
cd ~/IdeaProjects

git clone https://github.com/andreasparas1/MarketPlace-Team11.git
```

Edit the URI and ABSOLUTE_PATH variables in Constants.java to the correct DocRoot and Uri

### Edit build.gradle
Open the project and edit build.gradle file and replace the directory under flatDir with your own

### Set All JAR Files as Dependencies in Your Project
Close IntelliJ and reopen project

Select File → Project Structure...

Select Modules → project name → Dependencies.

Click the Add + button below Module SDK.

Select JARs or Directories...

Locate and select all of the JAR files in the lib folder and then click Open.

Click the checkboxes to select all of the files.

Click Apply and then OK.

### Configure Wildfly

Select Run → Edit Configurations...

Select Add new run configuration...

Under JBoss/Wildfly Server select Local

In the Deployment tab add the .war artifact

Click Apply

Under the Server Tab remove -1.0 and Select JRE 21

Click Apply and then OK.


