pipeline {
    agent any

    tools {
        maven 'Maven-3.9.9'
    }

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
        cron('0 11 * * *')  // Runs daily at 11:00 AM
    }

    stages {

        stage('Checkout') {
            steps {
                echo "Code already checked out by Jenkins Git integration"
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
                    bat "mvn test -DsuiteXml=${suiteFile} -Dbrowser=${params.BROWSER} -Dheadless=${params.HEADLESS} -Denv=${params.ENV}"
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

            // Generate rerun.xml from this build's failed tests so next run can use Rerun Last Failed
            script {
                generateRerunXml()
            }

            // Archive rerun.xml so it can be inspected from the Jenkins build page
            archiveArtifacts artifacts: 'rerun.xml', allowEmptyArchive: true

            // Publish TestNG results
            testNG reportFilenamePattern: 'target/surefire-reports/testng-results.xml',
                   failureOnFailedTestConfig: false,
                   showFailedBuilds: true
            // Publish Allure report
            allure([
                includeProperties: false,
                jdk: '',
                reportBuildPolicy: 'ALWAYS',
                results: [[path: 'allure-results']]
            ])
            // Send email with build result
            emailext(
                to: 'amit.agarwal2@squareyards.co.in',
                subject: "${currentBuild.currentResult}: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                body: """
<html>
<body>
<p><b>Build Result:</b> ${currentBuild.currentResult}</p>
<p><b>Job:</b> ${env.JOB_NAME}</p>
<p><b>Build Number:</b> ${env.BUILD_NUMBER}</p>
<p><b>Suite:</b> ${params.SUITE_XML}</p>
<p><b>Environment:</b> ${params.ENV}</p>
<p><b>Build URL:</b> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
<p><b>Allure Report:</b> <a href="${env.BUILD_URL}allure">${env.BUILD_URL}allure</a></p>
</body>
</html>
""",
                mimeType: 'text/html',
                attachLog: false
            )
        }

        success {
            echo "All smoke tests PASSED - Production is healthy!"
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

        # Load XML — ignore the DOCTYPE declaration so the parser does not try to fetch the DTD
        $settings = New-Object System.Xml.XmlReaderSettings
        $settings.DtdProcessing = [System.Xml.DtdProcessing]::Ignore
        $reader = [System.Xml.XmlReader]::Create($src, $settings)
        $xmlDoc = New-Object System.Xml.XmlDocument
        $xmlDoc.Load($reader)
        $reader.Close()

        # Collect failed test methods grouped by class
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
