let currentUser = null;

// ================== LOGIN CHECK ==================
fetch("getUser")
  .then(res => res.text())
  .then(user => {
      if (user === "null") {
          window.location.href = "login.html";
      } 
      else {
          currentUser = user;
          console.log("Logged in as:", currentUser);

          // ✅ username display
          let userDisplay = document.getElementById("usernameDisplay");
          if (userDisplay) {
              userDisplay.textContent = currentUser;
          }

          // ✅ attach search + filter listeners HERE
          let searchInput = document.getElementById("searchInput");
          let filterSelect = document.getElementById("filterSelect");

          if (searchInput) {
              searchInput.addEventListener("input", loadReports);
          }

          if (filterSelect) {
              filterSelect.addEventListener("change", loadReports);
          }

          // ✅ finally load reports
          loadReports();
      }
});

// ================== ADD COMMENT ==================
function addComment(reportId){
    let input = document.getElementById("comment-"+reportId);
    let text = input.value;

    if(text.trim() === "") return;

    fetch("addComment", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: `reportId=${reportId}&commentText=${text}`
    })
    .then(res => res.text())
    .then(msg => {
        console.log(msg);
        loadReports();
    });
}

// ================== LOAD COMMENTS ==================
function loadComments(reportId){
    fetch(`getComments?reportId=${reportId}`)
    .then(res => res.json())
    .then(comments => {

        let container = document.getElementById("comments-"+reportId);
        if(!container) return;

        container.innerHTML = "";

		comments.forEach(c => {

		    let formattedDate = "";

		    if (c.date) {
		        let d = new Date(c.date);
		        if (!isNaN(d)) {
		            formattedDate = d.toLocaleString();
		        }
		    }

		    container.innerHTML += `
		        <p>
		            <b>${c.user}:</b> ${c.text} <br>
		            <span style="font-size:11px; color:gray;">${formattedDate}</span>
		        </p>
		    `;
		});
    });
}


// ================== LOAD REPORTS ==================
function loadReports(){
    fetch("getReports")
    .then(res => res.json())
    .then(reports => {

        let container = document.getElementById("reportList");
        if (!container) return;

        container.innerHTML = "";

        if (reports.length === 0) {
            container.innerHTML = "<h3>No reports yet 🚀</h3><p>Be the first to report a scam!</p>";
            return;
        }
		
		// run search automatically
		let searchInput = document.getElementById("searchInput");
		let filterSelect = document.getElementById("filterSelect");

		let searchText = "";
		let filter = "all";

		if (searchInput) {
		    searchText = searchInput.value.toLowerCase();
		}

		if (filterSelect) {
		    filter = filterSelect.value;
		}

        reports.forEach(r => {

            let formattedDate = "Date not available";
			
			//filter 
			let matchesSearch =
					        r.company.toLowerCase().includes(searchText) ||
					        r.job.toLowerCase().includes(searchText);

					    
			let type = r.legitVotes > r.scamVotes ? "legit" : "scam";

			let matchesFilter =
					        filter === "all" || filter === type;

			if (!matchesSearch || !matchesFilter) return;
						
            if (r.dateReported) {
                let d = new Date(r.dateReported);
                if (!isNaN(d)) {
                    formattedDate = d.toLocaleString();
                }
            }

            let borderClass = r.legitVotes > r.scamVotes ? "legitPost" : "scamPost";

            container.innerHTML += `
            <div class="jobCard ${borderClass}">

                <h3>${r.job}</h3>

                <p><b>Company:</b> ${r.company}</p>

                <p>${r.description}</p>

                <!-- META INFO -->
                <p style="font-size: 12px; color: gray;">
                    Reported by: ${r.reportedBy || "Anonymous"} <br>
                    Date reported: ${formattedDate}
                </p>

                <p>
                  ${r.legitVotes > r.scamVotes 
                    ? '<span style="color:green; font-weight:bold;">Legit</span>' 
                    : '<span style="color:red; font-weight:bold;">Scam</span>'}
                </p>

                <!-- VOTES -->
                <div class="votes">
                    <button class="legitBtn" onclick="vote('${r.id}', 'legit')">Legit</button>
                    <button class="scamBtn" onclick="vote('${r.id}', 'scam')">Scam</button>
                </div>

                <p>Legit: ${r.legitVotes} | Scam: ${r.scamVotes}</p>
				
				<div class="commentSection">
					<input id="comment-${r.id}" type="text" placeholder="Write a comment">
					<button onclick="addComment('${r.id}')">Post</button>
				</div>
				<div id="comments-${r.id}" class="comments"></div>
            </div>
            `;
			loadComments(r.id);
        });
    });
}


// ================== VOTE ==================
function vote(reportId, type){
    fetch("vote", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: `reportId=${reportId}&voteType=${type}`
    })
    .then(res => res.text())
    .then(msg => {
        console.log(msg);
        loadReports();
    });
}

// ================== LOGOUT ==================
function logout(){
    fetch("logout")
    .then(() => {
        window.location.href = "login.html";
    });
}