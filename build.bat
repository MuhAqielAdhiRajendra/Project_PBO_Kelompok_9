@echo off
rem Build InfoBeasiswa.jar. Butuh JDK (javac + jar) di PATH.
rmdir /s /q build 2>nul
mkdir build
rem path dikutip (folder proyek bisa berspasi) dan pakai "/" karena javac membaca "\" dalam kutip sebagai escape
setlocal enabledelayedexpansion
(for /r src %%f in (*.java) do @(set "p=%%f" & echo "!p:\=/!")) > sources.txt
javac --release 8 -encoding UTF-8 -d build @sources.txt || exit /b 1
del sources.txt
rem shim Oracle "javapath" tidak menyertakan jar.exe; kalau begitu panggil tool jar lewat java (JDK 9+)
where jar >nul 2>nul
if errorlevel 1 (set "JAR=java --module jdk.jartool/sun.tools.jar.Main") else (set "JAR=jar")
%JAR% cfe InfoBeasiswa.jar beasiswa.Main -C build . || exit /b 1
echo Selesai: InfoBeasiswa.jar  (jalankan: java -jar InfoBeasiswa.jar)
