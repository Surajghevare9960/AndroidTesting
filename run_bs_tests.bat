@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo Running HRMS tests on BrowserStack...
call mvnw.cmd clean test -Dsurefire.suiteXmlFiles=testng.xml 2>&1
