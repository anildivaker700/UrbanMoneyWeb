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
                'calculator.xml',
                'vehicle-loan.xml',
                'bank-loan.xml',
                'credit-card.xml',
                'cibil.xml',
                'knowledge-hub.xml',
                'footer-navigation.xml',
                'homepage-full.xml',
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
        booleanParam(
            name: 'SEND_EMAIL',
            defaultValue: true,
            description: 'Send test result email after build completes'
        )
        string(
            name: 'EMAIL_RECIPIENTS',
            defaultValue: 'amitagarwalsy@gmail.com',
            description: 'Comma-separated list of email recipients for test reports. Add or remove addresses here.'
        )
    }

    triggers {
        cron('0 11 * * *')
    }

    stages {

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
                    // bat(returnStdout) includes the prompt line — grab only the last non-empty line
                    def raw = bat(
                        returnStdout: true,
                        script: 'if exist target\\allure-results (dir /b target\\allure-results | find /c ".json") else (echo 0)'
                    )
                    def resultCount = raw.trim().tokenize('\n').last().trim().toInteger()
                    echo "Allure result files found: ${resultCount}"

                    if (resultCount > 0) {
                        bat "\"C:\\Program Files\\apache-maven-3.9.12\\bin\\mvn\" allure:report -q"
                        echo "Allure HTML report generated at target/allure-report"
                    } else {
                        echo "WARNING: No allure result files — skipping report generation"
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

            // Publish Allure HTML report as a Jenkins sidebar link
            script {
                if (fileExists('target/allure-report/index.html')) {
                    publishHTML(target: [
                        allowMissing         : false,
                        alwaysLinkToLastBuild: true,
                        keepAll              : true,
                        reportDir            : 'target/allure-report',
                        reportFiles          : 'index.html',
                        reportName           : 'Allure Report',
                        reportTitles         : 'Allure Report'
                    ])
                } else {
                    echo "Allure report not found — skipping publishHTML"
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
                // Parse test counts from testng-results.xml
                def total = 0, passed = 0, failed = 0, skipped = 0
                def xmlFile = 'target/surefire-reports/testng-results.xml'
                if (fileExists(xmlFile)) {
                    def xmlContent = readFile(xmlFile)
                    def totalMatch   = xmlContent =~ /total="(\d+)"/
                    def passedMatch  = xmlContent =~ /passed="(\d+)"/
                    def failedMatch  = xmlContent =~ /failed="(\d+)"/
                    def skippedMatch = xmlContent =~ /skipped="(\d+)"/
                    if (totalMatch)   total   = totalMatch[0][1].toInteger()
                    if (passedMatch)  passed  = passedMatch[0][1].toInteger()
                    if (failedMatch)  failed  = failedMatch[0][1].toInteger()
                    if (skippedMatch) skipped = skippedMatch[0][1].toInteger()
                }

                if (!params.SEND_EMAIL) {
                    echo "SEND_EMAIL=false — skipping email notification."
                    return
                }

                def buildUrl    = "http://10.0.4.66:8080/job/${env.JOB_NAME}/${env.BUILD_NUMBER}/"
                def statusBadge = currentBuild.currentResult == 'SUCCESS'  ? '#dcfce7' : (currentBuild.currentResult == 'UNSTABLE' ? '#fef9c3' : '#fee2e2')
                def statusText  = currentBuild.currentResult == 'SUCCESS'  ? '#15803d' : (currentBuild.currentResult == 'UNSTABLE' ? '#92400e' : '#991b1b')
                def statusIcon  = currentBuild.currentResult == 'SUCCESS'  ? '✓ Passed' : (currentBuild.currentResult == 'UNSTABLE' ? 'Still Unstable' : '✗ Failed')

                emailext(
                    from: 'UrbanMoney QA <mytested784@gmail.com>',
                    to: params.EMAIL_RECIPIENTS,
                    subject: "[${currentBuild.currentResult}] ${env.JOB_NAME} — Build #${env.BUILD_NUMBER} | ${params.SUITE_XML}",
                    mimeType: 'text/html',
                    attachLog: false,
                    body: """<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"></head>
<body style="margin:0;padding:0;background:#f4f4f8;font-family:'Segoe UI',Arial,sans-serif;">
<table width="100%" cellpadding="0" cellspacing="0" style="background:#f4f4f8;padding:32px 0;">
  <tr><td align="center">
    <table width="600" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:12px;overflow:hidden;box-shadow:0 4px 20px rgba(0,0,0,0.08);">

      <!-- HEADER -->
      <tr>
        <td style="background:linear-gradient(135deg,#6B2FBA 0%,#9333ea 60%,#7c3aed 100%);padding:28px 32px 24px;">
          <table width="100%" cellpadding="0" cellspacing="0">
            <tr>
              <td>
                <div style="display:inline-block;background:rgba(255,255,255,0.2);color:#fff;font-size:11px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;padding:5px 14px;border-radius:20px;margin-bottom:14px;">🚀 UrbanMoney QA</div>
                <div style="font-size:26px;font-weight:800;color:#ffffff;margin-bottom:6px;">Test Execution Report</div>
                <div style="font-size:13px;color:rgba(255,255,255,0.8);">${env.JOB_NAME}</div>
              </td>
              <td align="right" valign="top">
                <div style="background:${statusBadge};color:${statusText};font-size:12px;font-weight:700;padding:6px 14px;border-radius:20px;margin-bottom:8px;white-space:nowrap;">${statusIcon}</div>
                <div style="color:rgba(255,255,255,0.7);font-size:12px;text-align:right;">Build #${env.BUILD_NUMBER}</div>
              </td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- STATS -->
      <tr>
        <td style="padding:28px 32px 20px;">
          <table width="100%" cellpadding="0" cellspacing="0">
            <tr>
              <td style="text-align:center;padding:16px 6px;background:#f8f7ff;border-radius:10px;border:1px solid #ede9fe;">
                <div style="font-size:22px;margin-bottom:4px;">✏️</div>
                <div style="font-size:28px;font-weight:800;color:#6B2FBA;">${total}</div>
                <div style="font-size:10px;color:#6b7280;font-weight:700;letter-spacing:1px;text-transform:uppercase;margin-top:4px;">TOTAL</div>
              </td>
              <td width="8px"></td>
              <td style="text-align:center;padding:16px 6px;background:#f0fdf4;border-radius:10px;border:1px solid #bbf7d0;">
                <div style="font-size:22px;margin-bottom:4px;">✅</div>
                <div style="font-size:28px;font-weight:800;color:#16a34a;">${passed}</div>
                <div style="font-size:10px;color:#6b7280;font-weight:700;letter-spacing:1px;text-transform:uppercase;margin-top:4px;">PASSED</div>
              </td>
              <td width="8px"></td>
              <td style="text-align:center;padding:16px 6px;background:#fff5f5;border-radius:10px;border:1px solid #fecaca;">
                <div style="font-size:22px;margin-bottom:4px;">❌</div>
                <div style="font-size:28px;font-weight:800;color:#dc2626;">${failed}</div>
                <div style="font-size:10px;color:#6b7280;font-weight:700;letter-spacing:1px;text-transform:uppercase;margin-top:4px;">FAILED</div>
              </td>
              <td width="8px"></td>
              <td style="text-align:center;padding:16px 6px;background:#fffbeb;border-radius:10px;border:1px solid #fde68a;">
                <div style="font-size:22px;margin-bottom:4px;">⏭️</div>
                <div style="font-size:28px;font-weight:800;color:#d97706;">${skipped}</div>
                <div style="font-size:10px;color:#6b7280;font-weight:700;letter-spacing:1px;text-transform:uppercase;margin-top:4px;">SKIPPED</div>
              </td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- INFO ROWS -->
      <tr>
        <td style="padding:0 32px 20px;">
          <table width="100%" cellpadding="0" cellspacing="0" style="font-size:13px;border:1px solid #e9e9f0;border-radius:8px;overflow:hidden;">
            <tr>
              <td style="padding:12px 16px;color:#6b7280;font-weight:600;font-size:11px;letter-spacing:1px;text-transform:uppercase;background:#fafafa;width:38%;border-bottom:1px solid #e9e9f0;">🌐 ENVIRONMENT</td>
              <td style="padding:12px 16px;color:#1f2937;font-weight:600;text-align:right;border-bottom:1px solid #e9e9f0;">${params.ENV.toUpperCase()}</td>
            </tr>
            <tr>
              <td style="padding:12px 16px;color:#6b7280;font-weight:600;font-size:11px;letter-spacing:1px;text-transform:uppercase;background:#fafafa;border-bottom:1px solid #e9e9f0;">🖥️ BROWSER</td>
              <td style="padding:12px 16px;color:#1f2937;font-weight:600;text-align:right;border-bottom:1px solid #e9e9f0;">${params.BROWSER}</td>
            </tr>
            <tr>
              <td style="padding:12px 16px;color:#6b7280;font-weight:600;font-size:11px;letter-spacing:1px;text-transform:uppercase;background:#fafafa;">📋 SUITE</td>
              <td style="padding:12px 16px;color:#1f2937;font-weight:600;text-align:right;">${params.SUITE_XML}</td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- BUTTONS -->
      <tr>
        <td style="padding:8px 32px 28px;">
          <table cellpadding="0" cellspacing="0" width="100%">
            <tr>
              <td style="padding-right:8px;" width="50%">
                <a href="${buildUrl}Allure_20Report/" style="display:block;text-align:center;background:linear-gradient(135deg,#6B2FBA,#9333ea);color:#fff;padding:13px 20px;border-radius:8px;text-decoration:none;font-size:14px;font-weight:700;">📊 View Allure Report</a>
              </td>
              <td width="50%">
                <a href="${buildUrl}" style="display:block;text-align:center;background:#ffffff;color:#6B2FBA;padding:12px 20px;border-radius:8px;text-decoration:none;font-size:14px;font-weight:700;border:2px solid #6B2FBA;">🔗 View Jenkins Build</a>
              </td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- FOOTER -->
      <tr>
        <td style="padding:16px 32px 20px;border-top:1px solid #f0f0f5;">
          <table width="100%" cellpadding="0" cellspacing="0">
            <tr>
              <td>
                <div style="font-size:10px;color:#9ca3af;letter-spacing:1px;text-transform:uppercase;margin-bottom:2px;">AUTOMATED BY</div>
                <div style="font-size:15px;font-weight:700;color:#1f2937;">Amit Agarwal</div>
              </td>
              <td align="right">
                <div style="font-size:11px;color:#6B2FBA;font-weight:600;">UrbanMoney QA Automation</div>
              </td>
            </tr>
          </table>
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
