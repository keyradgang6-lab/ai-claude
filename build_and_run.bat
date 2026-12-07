@echo off
echo Building Claudelink...
./gradlew clean build

if %errorlevel% neq 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo.
echo Build successful!
echo JAR location: build\libs\claudelink-1.0.0.jar
echo.
echo To run with Fabric:
echo   ./gradlew runClient
echo.
echo To connect Claude Code:
echo   Copy claude_mcp_config.json to your Claude Code config
echo   Or add this to .mcp.json:
echo   {
echo     "mcpServers": {
echo       "claudelink": {
echo         "command": "java",
echo         "args": ["-jar", "C:\\workspace\\claudelink\\build\\libs\\claudelink-1.0.0.jar"]
echo       }
echo     }
echo   }
echo.
pause