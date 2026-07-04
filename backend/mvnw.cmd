@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script
@REM
@REM Required ENV vars:
@REM JAVA_HOME - Location of a JDK home dir
@REM
@REM Optional ENV vars
@REM MAVEN_BATCH_ECHO - set to 'on' to enable the echoing of the batch commands
@REM MAVEN_BATCH_PAUSE - set to 'on' to wait for a key stroke before ending
@REM MAVEN_OPTS - parameters passed to the Java VM when running Maven
@REM     e.g. to debug Maven itself, use
@REM     set MAVEN_OPTS=-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=8000
@REM MAVEN_SKIP_RC - flag to avoid loading of mavenrc files
@REM ----------------------------------------------------------------------------

@REM Begin all vars with double underscore to prevent conflict with other vars in the parent shell
@echo off
@REM set title of command prompt window
title %0
@REM enable echoing by setting MAVEN_BATCH_ECHO to 'on'
@if "%MAVEN_BATCH_ECHO%" == "on"  echo %MAVEN_BATCH_ECHO%

@REM set %HOME% to equivalent of $HOME
if "%HOME%" == "" (set "HOME=%USERPROFILE%")

@REM Execute a user defined script before this one
@if not "%MAVEN_SKIP_RC%" == "true" (
  if exist "%HOME%\mavenrc_pre.bat" call "%HOME%\mavenrc_pre.bat"
  if exist "%HOME%\mavenrc_pre.cmd" call "%HOME%\mavenrc_pre.cmd"
)

@setlocal

@set DIRNAME=%~dp0
@if "%DIRNAME%" == "" set DIRNAME=.\

@REM Enable standard gates for Java pathing
@set APP_BASE_NAME=%~n0
@set APP_HOME=%DIRNAME%

@REM Resolve DBG mode
@set MAVEN_OPTS=%MAVEN_OPTS%

@REM Find the wrapper jar
@set WRAPPER_JAR="%APP_HOME%.mvn\wrapper\maven-wrapper.jar"
@set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@REM Download the wrapper jar if not found
@if exist %WRAPPER_JAR% (
    goto run
)

@echo Downloading Maven Wrapper JAR...
@powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar', '%WRAPPER_JAR%')"
@if not exist %WRAPPER_JAR% (
    @echo Error: Could not download Maven wrapper JAR.
    @exit /b 1
)

:run
@REM Find Java
@if not "%JAVA_HOME%" == "" goto valUseJavaHome

@set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
@if %ERRORLEVEL% equ 0 goto init

@echo.
@echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
@echo.
@echo Please set the JAVA_HOME variable in your environment to match the
@echo location of your Java installation.
@goto fail

:valUseJavaHome
@set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
@if exist "%JAVA_EXE%" goto init

@echo.
@echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
@echo.
@echo Please set the JAVA_HOME variable in your environment to match the
@echo location of your Java installation.
@goto fail

:init
@REM Setup the command line

@set MAVEN_CMD_LINE_ARGS=%*

@REM Execute Maven
"%JAVA_EXE%" %MAVEN_OPTS% -classpath %WRAPPER_JAR% %WRAPPER_LAUNCHER% %MAVEN_CMD_LINE_ARGS%
@if %ERRORLEVEL% neq 0 goto fail
@goto mainEnd

:fail
@exit /b 1

:mainEnd
@endlocal
@if "%MAVEN_BATCH_PAUSE%" == "on" pause
