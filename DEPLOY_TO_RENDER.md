# CampusCare (BBS-UTECH) · Deployment Guide

Aapke project me **`index.html`** create kar di gayi hai, jisme **Mobile App Interface** aur **Web Dashboard** dono interactive chalti hain. 

Render par live chalane ke **3 aasan steps** ye hain:

---

## Step 1: Code ko GitHub par upload karna

Agar aapke paas GitHub account hai:
1. [GitHub.com](https://github.com) par login karen aur **"New repository"** par click karen.
2. Repo ka naam rakhen: `campuscare-bbsutech` aur **Create repository** dabayein.
3. Apne project folder `E:\CampusCare-Java` me terminal khol kar ye commands run karen:

```bash
git init
git add .
git commit -m "CampusCare BBS-UTECH Live Release"
git branch -M main
git remote add origin https://github.com/APNA_GITHUB_USERNAME/campuscare-bbsutech.git
git push -u origin main
```

*(Agar command line mushkil lagti hai, toh aap GitHub ki website par "uploading an existing file" par click karke folder ki files drag and drop bhi kar sakte hain).*

---

## Step 2: Render.com par Live Chalana

1. [Render.com](https://render.com) par jayein aur **Sign In with GitHub** karen.
2. Dashboard par blue button **"New +"** par click karen aur **"Static Site"** select karen.
3. List me se apni repository `campuscare-bbsutech` ko **Connect** karen.
4. Settings fill karen:
   - **Name:** `campuscare-bbsutech`
   - **Branch:** `main`
   - **Build Command:** *(Ise bilkul khaali chhor den)*
   - **Publish Directory:** `.` *(Sirf ek dot `.` lagayein)*
5. Neeche **"Create Static Site"** par click kar den!

---

## Step 3: Aapka Live Link Ready! 🎉

10 se 20 second ke andar Render aapko ek live link de dega:
```text
https://campuscare-bbsutech.onrender.com
```

- **Mobile par:** Yeh link mobile ke browser me kholenge toh proper Touch Mobile App chalegi.
- **Laptop par:** Laptop browser me full web dashboard open hoga.
- **Sir / Examiners ko:** Aap direct yeh link WhatsApp ya email se bhej sakte hain.
