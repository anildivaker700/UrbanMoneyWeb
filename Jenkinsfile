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
                def statusColor  = currentBuild.currentResult == 'SUCCESS' ? '#16a34a' : (currentBuild.currentResult == 'UNSTABLE' ? '#d97706' : '#dc2626')
                def statusBadge  = currentBuild.currentResult == 'SUCCESS' ? '#dcfce7' : (currentBuild.currentResult == 'UNSTABLE' ? '#fef9c3' : '#fee2e2')
                def statusText   = currentBuild.currentResult == 'SUCCESS' ? '#15803d' : (currentBuild.currentResult == 'UNSTABLE' ? '#92400e' : '#991b1b')
                def statusIcon   = currentBuild.currentResult == 'SUCCESS' ? '✅ PASSED' : (currentBuild.currentResult == 'UNSTABLE' ? '⚠️ UNSTABLE' : '❌ FAILED')
                emailext(
                    from: 'UrbanMoney QA <mytested784@gmail.com>',
                    to: 'testq3222@gmail.com',
                    subject: "[${currentBuild.currentResult}] ${env.JOB_NAME} — Build #${env.BUILD_NUMBER} | ${params.SUITE_XML}",
                    mimeType: 'text/html',
                    attachLog: false,
                    body: """<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"></head>
<body style="margin:0;padding:0;background:#0f0a1e;font-family:'Segoe UI',Arial,sans-serif;">
<table width="100%" cellpadding="0" cellspacing="0" style="background:#0f0a1e;padding:32px 0;">
  <tr><td align="center">
    <table width="620" cellpadding="0" cellspacing="0" style="background:#1a1033;border-radius:12px;overflow:hidden;box-shadow:0 8px 32px rgba(107,47,186,0.4);">

      <!-- TOP GRADIENT BAR -->
      <tr>
        <td style="height:4px;background:linear-gradient(90deg,#6B2FBA,#D946A8);"></td>
      </tr>

      <!-- HEADER -->
      <tr>
        <td style="padding:28px 36px 24px;">
          <table width="100%" cellpadding="0" cellspacing="0">
            <tr>
              <td>
                <div style="font-size:11px;color:#8b5cf6;font-weight:700;letter-spacing:2px;text-transform:uppercase;margin-bottom:4px;">UrbanMoney QA Automation</div>
                <div style="font-size:22px;font-weight:700;color:#f3f0ff;letter-spacing:0.3px;">Test Execution Report</div>
              </td>
              <td align="right" valign="top">
                <div style="display:inline-block;background:${statusBadge};color:${statusText};font-size:13px;font-weight:700;padding:6px 16px;border-radius:20px;border:1px solid ${statusColor};">
                  ${statusIcon}
                </div>
              </td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- DIVIDER -->
      <tr><td style="padding:0 36px;"><div style="height:1px;background:linear-gradient(90deg,#6B2FBA44,#D946A844);"></div></td></tr>

      <!-- BUILD INFO GRID -->
      <tr>
        <td style="padding:24px 36px 8px;">
          <table width="100%" cellpadding="0" cellspacing="0" style="font-size:13px;">

            <tr>
              <td width="50%" style="padding:8px 12px 8px 0;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Job</div>
                <div style="color:#e9d5ff;font-weight:600;">${env.JOB_NAME}</div>
              </td>
              <td width="50%" style="padding:8px 0 8px 12px;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Build</div>
                <div style="color:#e9d5ff;font-weight:600;">#${env.BUILD_NUMBER}</div>
              </td>
            </tr>

            <tr><td colspan="2" style="padding:0;"><div style="height:1px;background:#2d1f4e;margin:4px 0;"></div></td></tr>

            <tr>
              <td width="50%" style="padding:8px 12px 8px 0;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Suite</div>
                <div style="color:#e9d5ff;font-weight:600;">${params.SUITE_XML}</div>
              </td>
              <td width="50%" style="padding:8px 0 8px 12px;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Run Mode</div>
                <div style="color:#e9d5ff;font-weight:600;">${params.RUN_MODE}</div>
              </td>
            </tr>

            <tr><td colspan="2" style="padding:0;"><div style="height:1px;background:#2d1f4e;margin:4px 0;"></div></td></tr>

            <tr>
              <td width="50%" style="padding:8px 12px 8px 0;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Browser</div>
                <div style="color:#e9d5ff;font-weight:600;">${params.BROWSER}&nbsp;&nbsp;<span style="background:#2d1f4e;color:#a78bfa;font-size:11px;padding:2px 8px;border-radius:10px;">${params.HEADLESS ? 'Headless' : 'UI'}</span></div>
              </td>
              <td width="50%" style="padding:8px 0 8px 12px;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Environment</div>
                <div style="color:#e9d5ff;font-weight:600;">${params.ENV.toUpperCase()}</div>
              </td>
            </tr>

            <tr><td colspan="2" style="padding:0;"><div style="height:1px;background:#2d1f4e;margin:4px 0;"></div></td></tr>

            <tr>
              <td width="50%" style="padding:8px 12px 8px 0;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Duration</div>
                <div style="color:#e9d5ff;font-weight:600;">${currentBuild.durationString}</div>
              </td>
              <td width="50%" style="padding:8px 0 8px 12px;vertical-align:top;">
                <div style="color:#7c3aed;font-size:10px;font-weight:700;letter-spacing:1.5px;text-transform:uppercase;margin-bottom:4px;">Status</div>
                <div style="color:${statusColor};font-weight:700;">${currentBuild.currentResult}</div>
              </td>
            </tr>

          </table>
        </td>
      </tr>

      <!-- BUTTONS -->
      <tr>
        <td style="padding:20px 36px 28px;">
          <table cellpadding="0" cellspacing="0">
            <tr>
              <td style="padding-right:10px;">
                <a href="${env.BUILD_URL}" style="display:inline-block;background:linear-gradient(135deg,#6B2FBA,#8b5cf6);color:#fff;padding:11px 22px;border-radius:8px;text-decoration:none;font-size:13px;font-weight:700;">
                  View Build
                </a>
              </td>
              <td style="padding-right:10px;">
                <a href="${env.BUILD_URL}Allure_Report/" style="display:inline-block;background:linear-gradient(135deg,#D946A8,#f472b6);color:#fff;padding:11px 22px;border-radius:8px;text-decoration:none;font-size:13px;font-weight:700;">
                  Allure Report
                </a>
              </td>
              <td>
                <a href="${env.BUILD_URL}testReport/" style="display:inline-block;background:#2d1f4e;color:#c4b5fd;padding:11px 22px;border-radius:8px;text-decoration:none;font-size:13px;font-weight:700;border:1px solid #6B2FBA;">
                  TestNG Results
                </a>
              </td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- DIVIDER -->
      <tr><td style="padding:0 36px;"><div style="height:1px;background:linear-gradient(90deg,#6B2FBA44,#D946A844);"></div></td></tr>

      <!-- FOOTER -->
      <tr>
        <td style="padding:16px 36px;">
          <table width="100%" cellpadding="0" cellspacing="0">
            <tr>
              <td>
                <div style="font-size:11px;color:#6b7280;">Powered by Jenkins &amp; Selenium &nbsp;·&nbsp; ${new Date().format('dd MMM yyyy, hh:mm a')}</div>
              </td>
              <td align="right">
                <div style="font-size:10px;color:#c4b5fd;font-weight:600;">UrbanMoney QA Automation</div>
              </td>
            </tr>
          </table>
        </td>
      </tr>

      <!-- BOTTOM GRADIENT BAR -->
      <tr>
        <td style="height:4px;background:linear-gradient(90deg,#6B2FBA,#D946A8);border-radius:0 0 8px 8px;"></td>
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
