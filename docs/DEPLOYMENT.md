# Deploy to get a live link (Render)

1. Push this project to GitHub with `pom.xml`, `Dockerfile` and `render.yaml` at the top level of the repository.
2. Wait for the **build** check under the repository's Actions tab to turn green.
3. Sign in at https://render.com with GitHub.
4. Choose **New > Blueprint**, select the repository and apply it. It creates the web service and the database.
5. When the service shows **Live**, open its `https://….onrender.com` URL and add it to the README.

## Free plan limits
Checked in December 2026 at https://render.com/docs/free
- The site sleeps after 15 minutes without traffic; the next visit takes about a minute. Open it shortly before an evaluation or recording.
- The free database expires 30 days after creation. Deploy close to your submission date.

## Put the code on GitHub
Create an empty repository named `job-portal` (no README), unzip this project, then from inside the `job-portal` folder:

    git init
    git add .
    git commit -m "Job portal backend"
    git branch -M main
    git remote add origin https://github.com/YOUR_USERNAME/job-portal.git
    git push -u origin main
