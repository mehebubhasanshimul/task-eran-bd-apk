# Task Earning BD — Admin Payout Guide

## আয় কিভাবে হয়
- Rewarded ad সম্পূর্ণ দেখলে backend ৳১ + ১০ PTS দেয় (দিনে সর্বোচ্চ ২০, cooldown backend-এ)।
- Server task শেষ হলে task অনুযায়ী BDT + PTS।
- ১০০ server PTS = ৳১। Quiz/typing/micro practice point লোকাল, সরাসরি টাকা নয়।
- আসল আয় AdMob fill/revenue-এর ওপর নির্ভর করে। Ad না চললে (no-fill) আয়ও হবে না — কোনো গ্যারান্টি দেওয়া যাবে না।

## Withdraw queue
1. User Wallet থেকে bKash/Nagad, সর্বনিম্ন ৳৫০ request করে → status Pending, balance থেকে কাটা হয়।
2. Admin Supabase `withdrawals` table-এ pending row দেখে যাচাই করে: একই wallet-এ বারবার, অস্বাভাবিক দ্রুত balance, একাধিক account — সন্দেহ হলে Rejected।
3. ঠিক থাকলে নিজে bKash/Nagad-এ টাকা পাঠিয়ে status Approved করো।
4. Rejected করলে balance ফেরত দেওয়ার ব্যবস্থা backend-এ নিশ্চিত করো, user history-তে status দেখতে পায়।

## Anti-fraud
- Daily cap: rewarded ২০/দিন, task cooldown, একই task একবার।
- নিজের অ্যাড নিজে বারবার দেখা/ক্লিক করা নিষেধ — AdMob account ব্যান হতে পারে।
- Test ad থেকে কখনো real balance credit নয়।
