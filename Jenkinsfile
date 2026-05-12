pipeline {
    agent any

    parameters {
        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox', 'edge'],
            description: 'Browser to run tests on'
        )
        booleanParam(
            name: 'HEADLESS',
            defaultValue: false,
            description: 'Run browser in headless mode (no visible window). Recommended for CI servers.'
        )
        choice(
            name: 'SUITE_XML',
            choices: [
                'homepage.xml',
                'smokesuite.xml',
                'sanity.xml',
                'homepage-rerun.xml',
                'leadgenerationform.xml',
                'postproperty.xml',
                'listingdetailspage.xml',
                'projectlistingpage.xml',
                'propertylistingpage.xml',
                'footer.xml',
                'suites/demo.xml',
                'suites/agentsheader.xml',
                'suites/buyheader.xml',
                'suites/cityoptions.xml',
                'suites/footer.xml',
                'suites/homepage.xml',
                'suites/homepage-rerun-64.xml',
                'suites/leadgenerationform.xml',
                'suites/postproperty.xml',
                'suites/projectlistingpage.xml',
                'suites/projectpagefooter.xml',
                'suites/projectsheader.xml',
                'suites/propertylistingpage.xml',
                'suites/propertypagefooter.xml',
                'suites/rentheader.xml',
                'suites/resourcesheader.xml',
                'suites/servicesheader.xml'
            ],
            description: 'TestNG suite XML to run (ignored when RUN_MODE is Rerun Last Failed)'
        )
        choice(
            name: 'RUN_MODE',
            choices: ['Full Suite', 'Rerun Last Failed'],
            description: 'Full Suite: run the selected SUITE_XML | Rerun Last Failed: re-run only tests that failed in the previous build'
        )
        choice(
            name: 'ENV',
            choices: ['prod', 'stage'],
            description: 'Target environment'
        )
    }

    triggers {
        cron('0 11 * * *')
    }

    stages {

        stage('Checkout') {
            steps {
                checkout([
                    $class: 'GitSCM',
                    branches: [[name: '*/master']],
                    userRemoteConfigs: [[
                        url: 'https://gitlab.com/urbanmoney-group/UrbanMoney-project.git',
                        credentialsId: 'gitlab-credentials'
                    ]]
                ])
            }
        }

        stage('Clean Previous Results') {
            steps {
                bat '''
                    if exist target\\allure-results rmdir /s /q target\\allure-results
                    if exist target\\allure-report  rmdir /s /q target\\allure-report
                    if exist allure-results          rmdir /s /q allure-results
                    echo Cleaned previous allure artifacts
                '''
            }
        }

        stage('Run Suite') {
            steps {
                script {
                    def suiteFile
                    if (params.RUN_MODE == 'Rerun Last Failed') {
                        if (fileExists('rerun.xml')) {
                            suiteFile = 'rerun.xml'
                            echo "Rerunning last failed tests from rerun.xml"
                        } else {
                            error "rerun.xml not found — run Full Suite first so Jenkins can build the failed test list."
                        }
                    } else {
                        suiteFile = params.SUITE_XML
                    }
                    // Write allure results to target/allure-results — matches pom.xml allure-maven plugin config
                    bat "\"C:\\Program Files\\apache-maven-3.9.12\\bin\\mvn\" test " +
                        "-DsuiteXml=${suiteFile} " +
                        "-Dbrowser=${params.BROWSER} " +
                        "-Dheadless=${params.HEADLESS} " +
                        "-Denv=${params.ENV} " +
                        "-Dallure.results.directory=target/allure-results"
                }
            }
        }

        stage('Generate Allure Report') {
            steps {
                script {
                    // Verify results exist before generating report
                    def resultCount = bat(
                        returnStdout: true,
                        script: 'if exist target\\allure-results (dir /b target\\allure-results | find /c ".json") else (echo 0)'
                    ).trim()
                    echo "Allure result files found: ${resultCount}"

                    if (resultCount.toInteger() > 0) {
                        bat "\"C:\\Program Files\\apache-maven-3.9.12\\bin\\mvn\" allure:report -q"
                        echo "Allure HTML report generated at target/allure-report"
                    } else {
                        echo "WARNING: No allure result files found — skipping report generation"
                        echo "Check that allure-testng dependency is on the classpath and AspectJ weaving is working"
                    }
                }
            }
        }
    }

    post {

        failure {
            script {
                echo "============================================"
                echo "         TESTS FAILED - CHECK LOGS         "
                echo "============================================"
                try {
                    withCredentials([string(credentialsId: 'CLAUDE_API_KEY', variable: 'CLAUDE_API_KEY')]) {
                        bat """
                            claude --print "Tests have failed in the SquareYards Selenium framework. Please: 1) Read the surefire failure reports in target/surefire-reports/ 2) Identify the root cause of each failure 3) Fix the broken code in src/main/java or src/test/java 4) Commit the fixes to git with message 'Auto-fix: Claude AI fixed failing tests in build #${env.BUILD_NUMBER}' 5) Push to branch selenium-framework-clean" --allowedTools "Read,Edit,Write,Bash,Glob,Grep" > ai-analysis.txt 2>&1
                        """
                        def aiText = readFile('ai-analysis.txt')
                        echo "${aiText}"
                        archiveArtifacts artifacts: 'ai-analysis.txt', fingerprint: false
                    }
                } catch (Exception e) {
                    echo "Claude AI auto-fix skipped: ${e.message}"
                }
            }
        }

        always {
            echo "Build completed: ${currentBuild.currentResult}"

            // Generate rerun.xml for failed test re-runs
            script {
                generateRerunXml()
            }

            archiveArtifacts artifacts: 'rerun.xml', allowEmptyArchive: true

            // Archive the full Allure HTML report so it is always downloadable
            archiveArtifacts artifacts: 'target/allure-report/**', allowEmptyArchive: true

            // Allure Jenkins Plugin — works when Allure Commandline is configured in Manage Jenkins > Tools
            script {
                try {
                    allure([
                        commandline: 'allure',
                        includeProperties: false,
                        jdk: '',
                        reportBuildPolicy: 'ALWAYS',
                        results: [[path: 'target/allure-results']]
                    ])
                } catch (Exception e) {
                    echo "Allure Jenkins Plugin step skipped (tool not configured): ${e.message}"
                    echo "Report is still available via: Build > Artifacts > target/allure-report/index.html"
                }
            }

            // Publish TestNG results
            script {
                try {
                    testNG reportFilenamePattern: 'target/surefire-reports/testng-results.xml',
                           failureOnFailedTestConfig: false,
                           showFailedBuilds: true
                } catch (Exception e) {
                    echo "TestNG publisher skipped: ${e.message}"
                }
            }

            // Send email
            script {
                def statusColor = currentBuild.currentResult == 'SUCCESS' ? '#28a745' : (currentBuild.currentResult == 'UNSTABLE' ? '#ffc107' : '#dc3545')
                def statusIcon  = currentBuild.currentResult == 'SUCCESS' ? '✅' : (currentBuild.currentResult == 'UNSTABLE' ? '⚠️' : '❌')
                emailext(
                    from: 'Jenkins <mytest784@gmail.com>',
                    to: 'amitagarwalsy@gmail.com',
                    subject: "${statusIcon} ${currentBuild.currentResult}: ${env.JOB_NAME} — Build #${env.BUILD_NUMBER}",
                    mimeType: 'text/html',
                    attachLog: false,
                    body: """<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"></head>
<body style="margin:0;padding:0;background:#f4f6f9;font-family:Arial,sans-serif;">
  <table width="100%" cellpadding="0" cellspacing="0" style="background:#f4f6f9;padding:30px 0;">
    <tr><td align="center">
      <table width="620" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,0.08);">

        <tr>
          <td style="background:${statusColor};padding:24px 32px;text-align:center;">
            <h1 style="margin:0;color:#fff;font-size:22px;letter-spacing:0.5px;">
              ${statusIcon} Build ${currentBuild.currentResult}
            </h1>
            <p style="margin:6px 0 0;color:rgba(255,255,255,0.85);font-size:14px;">
              ${env.JOB_NAME} &nbsp;·&nbsp; Build #${env.BUILD_NUMBER}
            </p>
          </td>
        </tr>

        <tr>
          <td style="padding:28px 32px 8px;">
            <table width="100%" cellpadding="8" cellspacing="0" style="border-collapse:collapse;font-size:14px;">
              <tr style="background:#f8f9fa;">
                <td style="width:38%;color:#6c757d;font-weight:600;">Job Name</td>
                <td style="color:#212529;">${env.JOB_NAME}</td>
              </tr>
              <tr>
                <td style="color:#6c757d;font-weight:600;">Build Number</td>
                <td style="color:#212529;">#${env.BUILD_NUMBER}</td>
              </tr>
              <tr style="background:#f8f9fa;">
                <td style="color:#6c757d;font-weight:600;">Suite</td>
                <td style="color:#212529;">${params.SUITE_XML}</td>
              </tr>
              <tr>
                <td style="color:#6c757d;font-weight:600;">Browser</td>
                <td style="color:#212529;">${params.BROWSER} (headless: ${params.HEADLESS})</td>
              </tr>
              <tr style="background:#f8f9fa;">
                <td style="color:#6c757d;font-weight:600;">Environment</td>
                <td style="color:#212529;">${params.ENV}</td>
              </tr>
              <tr>
                <td style="color:#6c757d;font-weight:600;">Run Mode</td>
                <td style="color:#212529;">${params.RUN_MODE}</td>
              </tr>
              <tr style="background:#f8f9fa;">
                <td style="color:#6c757d;font-weight:600;">Duration</td>
                <td style="color:#212529;">${currentBuild.durationString}</td>
              </tr>
            </table>
          </td>
        </tr>

        <tr>
          <td style="padding:20px 32px 28px;text-align:center;">
            <a href="${env.BUILD_URL}" style="display:inline-block;background:#0066cc;color:#fff;padding:10px 24px;border-radius:5px;text-decoration:none;font-size:14px;font-weight:600;margin:4px;">
              View Build
            </a>
            <a href="${env.BUILD_URL}allure" style="display:inline-block;background:${statusColor};color:#fff;padding:10px 24px;border-radius:5px;text-decoration:none;font-size:14px;font-weight:600;margin:4px;">
              Allure Report
            </a>
            <a href="${env.BUILD_URL}artifact/target/allure-report/index.html" style="display:inline-block;background:#6c757d;color:#fff;padding:10px 24px;border-radius:5px;text-decoration:none;font-size:14px;font-weight:600;margin:4px;">
              Download Report
            </a>
          </td>
        </tr>

        <tr>
          <td style="background:#f8f9fa;padding:14px 32px;text-align:center;border-top:1px solid #dee2e6;">
            <p style="margin:0;color:#adb5bd;font-size:12px;">
              UrbanMoney Automation · Powered by Jenkins &amp; Selenium
            </p>
          </td>
        </tr>

      </table>
    </td></tr>
  </table>
</body>
</html>"""
                )
            }
        }

        success {
            echo "All tests PASSED!"
        }
    }
}

// ─── Helpers ────────────────────────────────────────────────────────────────

def generateRerunXml() {
    def src = 'target/surefire-reports/testng-results.xml'
    if (!fileExists(src)) {
        echo "testng-results.xml not found — skipping rerun.xml generation."
        return
    }

    powershell '''
        $src = "target/surefire-reports/testng-results.xml"
        $dst = "rerun.xml"

        $settings = New-Object System.Xml.XmlReaderSettings
        $settings.DtdProcessing = [System.Xml.DtdProcessing]::Ignore
        $reader = [System.Xml.XmlReader]::Create($src, $settings)
        $xmlDoc = New-Object System.Xml.XmlDocument
        $xmlDoc.Load($reader)
        $reader.Close()

        $failedMethods = @{}
        foreach ($class in $xmlDoc.GetElementsByTagName("class")) {
            $className = $class.GetAttribute("name")
            foreach ($method in $class.GetElementsByTagName("test-method")) {
                if ($method.GetAttribute("status") -eq "FAIL" -and $method.GetAttribute("is-config") -ne "true") {
                    $methodName = $method.GetAttribute("name")
                    if (-not $failedMethods.ContainsKey($className)) {
                        $failedMethods[$className] = [System.Collections.Generic.HashSet[string]]::new()
                    }
                    $failedMethods[$className].Add($methodName) | Out-Null
                }
            }
        }

        if ($failedMethods.Count -eq 0) {
            Write-Host "All tests passed — removing stale rerun.xml."
            if (Test-Path $dst) { Remove-Item $dst -Force }
            exit 0
        }

        $totalMethods = 0
        $failedMethods.Values | ForEach-Object { $totalMethods += $_.Count }
        Write-Host "Generating $dst — $totalMethods failed test(s) across $($failedMethods.Count) class(es)."

        $lines = [System.Collections.Generic.List[string]]::new()
        $lines.Add('<?xml version="1.0" encoding="UTF-8"?>')
        $lines.Add('<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">')
        $lines.Add('<suite name="Rerun Failed Tests" verbose="1">')
        $lines.Add('    <listeners>')
        $lines.Add('        <listener class-name="utils.ExtentTestListener"/>')
        $lines.Add('        <listener class-name="io.qameta.allure.testng.AllureTestNg"/>')
        $lines.Add('        <listener class-name="utils.RetryListener"/>')
        $lines.Add('        <listener class-name="utils.RetryResultCleaner"/>')
        $lines.Add('    </listeners>')
        $lines.Add('    <test name="Rerun Failed Tests">')
        $lines.Add('        <classes>')
        foreach ($className in ($failedMethods.Keys | Sort-Object)) {
            $lines.Add("            <class name=`"$className`">")
            $lines.Add('                <methods>')
            foreach ($method in ($failedMethods[$className] | Sort-Object)) {
                $lines.Add("                    <include name=`"$method`"/>")
            }
            $lines.Add('                </methods>')
            $lines.Add('            </class>')
        }
        $lines.Add('        </classes>')
        $lines.Add('    </test>')
        $lines.Add('</suite>')

        [System.IO.File]::WriteAllLines($dst, $lines, [System.Text.Encoding]::UTF8)
        Write-Host "rerun.xml written successfully."
    '''
}
