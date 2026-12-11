package com.example.data.local

data class GovtTaskGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val officialPortalName: String,
    val officialPortalUrl: String,
    val photoSpec: String,
    val requiredDocs: List<String>,
    val steps: List<String>,
    val helplineNote: String
)

object GovtGuidesData {

    val guides: List<GovtTaskGuide> = listOf(
        GovtTaskGuide(
            id = "guide_pan",
            title = "PAN Card Apply / Instant e-PAN",
            subtitle = "New PAN, Correction & Aadhaar-PAN Link",
            officialPortalName = "Income Tax India e-Filing",
            officialPortalUrl = "https://www.incometax.gov.in/",
            photoSpec = "Photo: 20–50 KB JPG • Signature: 10–20 KB JPG • Docs PDF: under 300 KB",
            requiredDocs = listOf(
                "Aadhaar Card (with linked active mobile number for OTP)",
                "Passport-size color photograph (white/light background)",
                "Black ink signature on plain white paper",
                "Proof of Date of Birth (Aadhaar / 10th Marksheet / Birth Certificate)"
            ),
            steps = listOf(
                "Open incometax.gov.in and choose Instant e-PAN or Link Aadhaar.",
                "Verify identity using your 12-digit Aadhaar number and SMS OTP.",
                "If applying through standard PAN form, keep Photo (under 50 KB) and Sign (under 20 KB) ready.",
                "Download e-PAN PDF immediately after Aadhaar e-KYC approval."
            ),
            helplineNote = "Never pay agents extra fees for e-PAN; Aadhaar e-KYC e-PAN on incometax.gov.in is free."
        ),
        GovtTaskGuide(
            id = "guide_aadhaar",
            title = "Aadhaar Card Update & Download",
            subtitle = "Address Update, PVC Card & Document Upload",
            officialPortalName = "UIDAI Official Portal",
            officialPortalUrl = "https://uidai.gov.in/",
            photoSpec = "Address / Identity Proof Scan: PDF/JPG under 2 MB",
            requiredDocs = listOf(
                "Active Aadhaar Card or Enrolment ID (EID)",
                "Registered mobile number for OTP login",
                "Valid Address Proof (Electricity/Water Bill, Bank Passbook, Passport, Voter ID)"
            ),
            steps = listOf(
                "Visit uidai.gov.in and open My Aadhaar -> Login with OTP.",
                "Select Address Update or Document Update and upload clear scan.",
                "Review preview carefully and save the SRN tracking number.",
                "Biometric/Photo/Mobile number updates require visiting an Aadhaar Seva Kendra."
            ),
            helplineNote = "Official UIDAI Toll-Free Helpline: 1947"
        ),
        GovtTaskGuide(
            id = "guide_passport",
            title = "Indian Passport Apply / Renewal",
            subtitle = "Fresh Passport, Re-issue & Police Verification",
            officialPortalName = "Passport Seva",
            officialPortalUrl = "https://www.passportindia.gov.in/",
            photoSpec = "Docs PDF/JPG clean scan (No agent links — book PSK slot online)",
            requiredDocs = listOf(
                "Aadhaar Card / Voter ID / Electricity Bill (Present Address Proof)",
                "PAN Card or 10th Marksheet (Date of Birth & Non-ECR check)",
                "Old Passport (only for Re-issue / Renewal)",
                "Original documents to carry in person at Passport Seva Kendra (PSK)"
            ),
            steps = listOf(
                "Register on passportindia.gov.in and fill Fresh/Re-issue application.",
                "Pay standard fee online and select your nearest PSK / POPSK appointment date.",
                "Carry all original documents on appointment day for photo & biometrics.",
                "Complete local Police Verification smoothly using the same address proof."
            ),
            helplineNote = "National Call Centre: 1800-258-1800"
        ),
        GovtTaskGuide(
            id = "guide_driving_dl",
            title = "Driving Licence & RC Services",
            subtitle = "Learner Licence, New DL, Renewal & Challan",
            officialPortalName = "Parivahan Sewa",
            officialPortalUrl = "https://parivahan.gov.in/",
            photoSpec = "Photo: 20–50 KB JPG • Signature: 10–20 KB JPG • Age/Address PDF: under 500 KB",
            requiredDocs = listOf(
                "Aadhaar Card (for contactless online Learner Licence e-KYC)",
                "Passport Photo + Signature scan",
                "Form 1 / Form 1A Medical Certificate (if age 40+ or commercial DL)",
                "Address & Age Proof (10th Marksheet / Passport / Birth Certificate)"
            ),
            steps = listOf(
                "Open parivahan.gov.in -> Online Services -> Driving Licence Related Services.",
                "Select your State and click Apply for Learner Licence via Aadhaar authentication.",
                "Upload Photo/Sign (use WebNexus Device Compressor for 20–50 KB) and pass online LL test.",
                "After 30 days of Learner Licence, book Permanent Driving Licence test slot."
            ),
            helplineNote = "Beware of fake challan SMS links—always verify challans directly on parivahan.gov.in."
        ),
        GovtTaskGuide(
            id = "guide_voter",
            title = "Voter ID (Form 6 / Correction)",
            subtitle = "New Voter Registration, Shifting & EPIC Download",
            officialPortalName = "ECI Voters' Service Portal",
            officialPortalUrl = "https://voters.eci.gov.in/",
            photoSpec = "Passport Photo: under 2 MB JPG (clean front-facing white background)",
            requiredDocs = listOf(
                "Passport-size color photo (taken within 6 months)",
                "Age Proof (Aadhaar / Birth Certificate / 10th Marksheet / PAN)",
                "Address Proof (Aadhaar / Ration Card / Bank Passbook / Utility Bill)"
            ),
            steps = listOf(
                "Sign up on voters.eci.gov.in using your mobile number.",
                "Choose Form 6 for New Voter or Form 8 for Correction / Address Shift.",
                "Upload clean photo and age/address proof documents and submit.",
                "Track Reference ID and download Digital e-EPIC once approved."
            ),
            helplineNote = "Election Commission Helpline: 1950"
        ),
        GovtTaskGuide(
            id = "guide_scholarship",
            title = "National Scholarship Portal (NSP)",
            subtitle = "OTR Registration, Fresh & Renewal Scholarships",
            officialPortalName = "National Scholarship Portal",
            officialPortalUrl = "https://scholarships.gov.in/",
            photoSpec = "Income/Caste/Bonafide PDF scans: under 200 KB each",
            requiredDocs = listOf(
                "One-Time Registration (OTR) ID & Aadhaar Number",
                "Active Aadhaar-seeded Bank Account Passbook",
                "Latest Income Certificate & Caste/Domicile Certificate (if applicable)",
                "Previous Year Marksheet & Institute Bonafide Certificate"
            ),
            steps = listOf(
                "Complete OTR (One-Time Registration) first on scholarships.gov.in.",
                "Log in with OTR ID and select your eligible Central/State/UGC scheme.",
                "Upload Income, Caste, and Marksheet PDFs (under 200 KB) cleanly.",
                "Submit form and inform your School/College nodal officer for verification."
            ),
            helplineNote = "Keep Aadhaar linked to your bank account (NPCI mapper) for direct DBT transfer."
        ),
        GovtTaskGuide(
            id = "guide_epfo",
            title = "PF / EPFO Balance, KYC & Claim",
            subtitle = "UAN Activation, Passbook & Advance Withdrawal",
            officialPortalName = "EPFO Official Portal",
            officialPortalUrl = "https://www.epfindia.gov.in/",
            photoSpec = "Cancelled Cheque / Passbook Image: 100–500 KB JPG",
            requiredDocs = listOf(
                "Active UAN (Universal Account Number) & Password",
                "Aadhaar, PAN, and Bank Account verified in UAN KYC",
                "Registered mobile number linked to Aadhaar for e-Sign OTP"
            ),
            steps = listOf(
                "Visit epfindia.gov.in -> Services -> For Employees -> Member UAN / Passbook.",
                "Verify under Manage -> KYC that Aadhaar, PAN, and Bank IFSC are approved.",
                "Go to Online Services -> Claim (Form 31/19/10C) and verify last 4 bank digits.",
                "Submit claim with Aadhaar OTP; track status under Track Claim Status."
            ),
            helplineNote = "Never share UAN password or OTP with anyone offering fast PF withdrawal."
        ),
        GovtTaskGuide(
            id = "guide_cyber",
            title = "Cyber Fraud & Scam Reporting",
            subtitle = "UPI Fraud, Fake APK, Harassment & Financial Freeze",
            officialPortalName = "National Cyber Crime Portal",
            officialPortalUrl = "https://cybercrime.gov.in/",
            photoSpec = "Screenshots / Transaction Receipt Images under 5 MB",
            requiredDocs = listOf(
                "Fraud Transaction ID / UTR Number & Bank Statement screenshot",
                "Scammer phone number, UPI ID, or fake URL / APK screenshot",
                "Date and exact time of incident"
            ),
            steps = listOf(
                "For financial/UPI fraud, dial 1930 immediately within the golden hour to freeze stolen funds.",
                "Open cybercrime.gov.in and file an official complaint with UTR & screenshots.",
                "Save the Acknowledgement Number to track police/bank action.",
                "Do not click refund links or install screen-sharing apps suggested by strangers."
            ),
            helplineNote = "24x7 National Cyber Fraud Helpline: 1930"
        )
    )
}
