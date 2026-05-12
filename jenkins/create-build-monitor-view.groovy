/**
 * Jenkins Script Console — Build Monitor View Setup
 *
 * How to run:
 *   1. Go to Manage Jenkins → Script Console
 *   2. Paste this entire script and click "Run"
 *
 * What it does:
 *   - Installs a Build Monitor View named "All Jobs Monitor"
 *   - Automatically includes ALL jobs via regex .*
 *   - Re-runs safely (deletes old view if it already exists)
 */

import jenkins.model.Jenkins
import hudson.model.AllView
import com.smartcodeltd.jenkinsci.plugins.buildmonitor.BuildMonitorView

def jenkins      = Jenkins.get()
def viewName     = "All Jobs Monitor"
def columnCount  = 3   // adjust: number of columns in the monitor grid

// ── Remove existing view if re-running this script ──────────────────────────
def existing = jenkins.getView(viewName)
if (existing) {
    jenkins.deleteView(existing)
    println "Removed existing view: ${viewName}"
}

// ── Create Build Monitor View ────────────────────────────────────────────────
def view = new BuildMonitorView(viewName)

// Use regex .* to include every job automatically (no manual additions needed)
view.setIncludeRegex(".*")

// Number of columns in the monitor grid
view.setColumnCount(columnCount)

// Show committer names on failing tiles
view.setDisplayCommitters(true)

// Cache connections for performance
view.setCacheConnections(true)

jenkins.addView(view)
view.save()

// ── Print summary ─────────────────────────────────────────────────────────────
def jobs = jenkins.getAllItems().findAll { view.contains(it) }
println "======================================================"
println " Build Monitor View created: '${viewName}'"
println " Columns : ${columnCount}"
println " Jobs matched (${jobs.size()}):"
jobs.each { println "   ✔ ${it.fullName}" }
println "======================================================"
println "Open: <your-jenkins-url>/view/${viewName.replace(' ', '%20')}/"
