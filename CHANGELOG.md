# Changelog

## v0.21.9 (2027-01-01)

Checked before this release was published, with a made-up Paperless server, with builds shrunk like the released one, and without a crash of PaperCtrl. **On a Samsung Galaxy S9:** updated from 0.21.8 with the app lock on, where a wrong PIN was refused and the right one opened the app. **On an Android emulator:** a field with choices was renamed, and the server received its choices unchanged; saved without a change, nothing was sent; one choice renamed, and the others stayed. In a document of 24 pages, the second page was dragged to the last row and back again, and the server received the order that was on the screen. In a scan of 14 pages, the first one went to the last row and back, with a copy of the app that had made-up pages in it. Also there: the filters of the documents, in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. Not tried: pages from a camera, a real Paperless server, a real finger, and a real fingerprint.

### Fixed
- **A custom field with choices can be renamed.** Paperless refused it when you only changed the name. The choices stay as they are.
- **A page can be dragged further than the pages on the screen.** Held near the upper or lower end, the list scrolls along, under "Manage pages" and in a scan. Before, the page stayed on the part you could see.
- A page you hold near its edge is the one that moves. At the lower edge nothing moved.
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. PaperCtrl has the same kind of panel; a narrow strip above it stays free now.

## v0.21.8 (2026-12-31)

Checked before this release was published, with a made-up Paperless server, and without a crash of PaperCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one: updated from 0.21.7 with the app lock on, where the PIN and the sign-in were kept and a wrong PIN was refused; a new PIN; the app lock turned off and on again, each with a restart; the lock page on its side in German at the largest text; a PDF picked on the phone and uploaded with a title, which reached the server whole; and 1.5, 12,75 and 0.05 typed key by key into a custom field, which were on the server and in the app exactly so afterwards. **On an Android emulator,** with copies shrunk the same way: a document's title, correspondent, type, storage path and a custom field changed; a note and a share link added; a tag, a storage path, a custom field and a correspondent made; every switch of the settings; a document saved to Downloads; the settings saved to a file and restored from it. All of it was still there after the app was closed and opened again. With the app lock on, the settings file was written whole, also when Android had ended PaperCtrl behind the file page and the PIN had to be typed first, and no empty file stayed behind when the sign-in or the list of servers couldn't be read. Numbers in custom fields: also a negative one, two in one document, one changed in its middle, one deleted, one pasted with spaces around it, one typed while the phone was turned, a whole number and an amount, each read from what the server received; and a number that wasn't touched kept its value. With copies that can be measured: something typed in the lowest field of every page, panel and question with a field, upright and on its side. **Not tried:** scanning with the camera, a real Paperless server, and a real finger.

### Fixed
- **Numbers with decimals typed into a custom field were saved wrong. Please look at yours once.** This is about custom fields of the type "Number" that you filled in or changed in PaperCtrl, in any version since 0.2.0. The field rewrote the number at every key: 1.5 was saved as 5, 12,75 as 75 and 0.05 as 5. Now it's saved as typed. PaperCtrl can't tell which numbers went wrong, so compare them with the document. Fields of the type "Whole number", amounts, and numbers that weren't changed in PaperCtrl aren't affected.
- **Searching on a phone on its side.** The search field stood partly behind the keyboard. The page's title makes way now while the keyboard is open.
- **Typing a note on a phone on its side.** The field for a new note was behind the keyboard; there too the title makes way.
- With the keyboard open on a phone on its side, the buttons of a question come right after its field, one swipe away. They stood behind the keyboard.
- Turning the app lock off in the same moment as a sign-in was being saved could leave that sign-in sealed with a lock that was gone, so that you had to sign in again.
- When the list of servers can't be read, a settings file you had asked for just before no longer stays behind empty. (What 0.21.7 did was found by reading the code.)

## v0.21.7 (2026-12-31)

Checked before this release was published, with a made-up Paperless server and without a crash of PaperCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one: updated from 0.21.6 with the app lock on, where the PIN and the sign-in were kept. The bar for selected documents lay under the tabs in 0.21.6; now it stands above them, and a tap on "Document type" opened its list. A share link with "Never" was made with the largest text, and the server got it without an end date. The app lock was turned off and on again, each with a restart. With the phone on its side and the largest text, the list of documents was scrolled, a document was selected with a long press, with the bar and the document both in sight, and a search was typed in two parts: the field stayed in sight above the keyboard, and the three documents were found. A document and the settings were looked at with the largest text upright, and on their side with the largest and the normal text. **On an Android emulator,** with copies that measure every page: German and French with the largest text upright, German on its side with the largest and the normal text, with the menus, panels and questions open. **Also on the emulator, with a copy shrunk like the released one,** a settings file was saved with the app lock on: once after more than five minutes on the page for choosing the file, and once after PaperCtrl was ended behind that page. Both times the PIN was asked first, and the file was written after it. With a saved sign-in that was damaged on purpose, the empty file was gone after the PIN, and the page said that the sign-in can't be opened. **Not tried:** a real server, the camera, notifications through ntfy, and a real finger.

### Fixed
- **The buttons for selected documents are above the tab bar.** On a phone, the bar that comes up after a long press on a document lay under the tabs, so that "Correspondent", "Document type" and "Add tags" could hardly be reached. This happened at every text size.
- **With the phone on its side, the list of documents has room.** The title, the search field and the filters stayed above it, so that with large text not one document was in sight while you were selecting. They scroll away with the list now.
- **A share link can be made without an end date with large text too.** With the largest text, only a narrow strip of the choice "Never" was left at the edge, and its word couldn't be read. The choices wrap to the next line now, also for a link to several documents.
- **With large text, the filters can be read whole.** The choices "Full text" and "Title and text" and the two buttons below them ended in dots, in German for example. They wrap to the next line now, and the buttons stand under each other.
- With large text or the phone on its side, a calendar can be scrolled to its last week and its buttons.
- **With large text or the phone on its side, a question uses more of the screen and scrolls as a whole,** so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- With large text, titles, names of documents, tags and files, and settings get more lines instead of ending in dots.
- With large text, "Empty trash", "Dismiss all" and "Clear finished" stand under the title of their page, which was cut or squeezed beside them.
- With large text, "Retry" stands under the text about labels that couldn't be loaded, which was squeezed into a narrow strip beside it.
- Leaving a page while it loads no longer shows an error. (Found by reading the code.)
- When the saved sign-in can't be opened, a settings file you had asked for just before no longer stays behind empty. (What 0.21.6 did was found by reading the code.)

## v0.21.6 (2026-12-28)

Checked before this release was published, on a Samsung Galaxy S9, with test builds shrunk like the released ones, a made-up Paperless server on a computer, made-up documents, and without a crash. **Saving.** With a tag that had been given on the server meanwhile, saving a new title sent only the title, and adding a tag kept the other one; when the server's answer had no tags in it, nothing was saved and the text stayed; a refused save kept the text. The same for permissions: a right given on the server meanwhile stayed, and without the permissions in the answer the page didn't open. **Choices:** changing only a field's name sent only that; a renamed choice, a new one with a comma and one added on the server meanwhile were all there afterwards, and a refused save kept what was typed. A currency of two letters couldn't be saved. **The inbox:** a held swipe counted once, after letting go, and not when the row was moved back; 0.21.5 counted while the finger was still down. A refused "Undo" said so and left the document out of the list. **Links:** refused, the link stayed in the list and the message said that it still works; without an answer it said that it isn't known; and one that was gone already left the list. **Unsaved changes:** Back and the arrow asked, "Keep editing" kept every field, "Discard" sent nothing, and there was no question when nothing had changed or it was put back; also with a half-written note, with the phone on its side, and with a save that took five seconds, which closed the page afterwards, or stayed when it was refused. **Sheets:** no line at the bottom, in the dark and light theme and on its side. **Settings file:** it was written whole after Android had ended PaperCtrl behind the file page; and when the settings couldn't be read, no new file was left and an earlier one stayed as it was. **Last:** after updating from 0.21.5 with the app lock on, the sign-in and the PIN stayed and a wrong one was refused; the lock off and on again, each with a restart; and the PIN page with the phone on its side, in Dutch and German with large text. **The questions that scroll** came after everything but "Last"; after that change, the question about unsaved changes was read to its end in German with the largest text and the phone on its side, and both its buttons were tapped, on the S9 and on an Android emulator. **On the emulator only:** the settings page in German with the largest text; updating from 0.21.5 with the lock on again, the PIN page with the phone on its side, and Cancel and Back while it was saving; a made-up finger, which could only be turned on with the PIN and then opened the app; and the pages in Dutch, German and French, with large text and in the light theme. **Not tried again,** because nothing in them changed: uploads and "Forgot PIN?". **Not tried:** a real server and a real finger. **Known:** when the app lock comes on while you are typing on a document's page, what you typed there is lost, as before.

### Fixed
- **When Paperless refuses to revoke a link, PaperCtrl says that the link still works,** and the message stays on the sheet. Before, it only named the error for a moment.
- **"Undo" in the inbox says so when Paperless refuses it,** and shows what Paperless has. Before, the document came back in the list although Paperless still had it out of the inbox.
- **Leaving a document with unsaved changes or a half-written note asks first.** Before, going back dropped them without a word. While something is being saved, the page closes once Paperless has it.
- No thin line runs across the button at the bottom of a sheet any more.
- With large text and the phone on its side, the words of a question can be scrolled. Before, their end was cut off.
- **A swipe in the inbox only counts once, after you lift your finger.** While you hold the row, you can still move it back. Before, it counted while your finger was still down, so moving it back didn't help.
- **Saving a document only changes what you changed.** Before, all its tags and custom fields were sent as they were when you opened it, so a tag that a workflow had added since was taken off again. The same for the owner and permissions. PaperCtrl reads the document again right before it saves; when it can't, nothing is saved and what you typed stays.
- **The choices of a "Choice" field each have a row of their own.** Before, they were one text split at commas: a choice with a comma in it became two new ones as soon as the field was saved, even after changing only its name, and Paperless then emptied that value in your documents. The same happened to a renamed choice; it now stays the same choice. Removing one asks first.
- A half-typed currency of a money field can no longer be saved; before, it removed the field's currency.
- Saving a tag, correspondent, type, path or field only sends what you changed.
- Changing permissions no longer throws away details of the document that you hadn't saved yet. Found by reading the code.
- When your settings can't be read, exporting them leaves no empty file behind, also when Android closed PaperCtrl while you chose the file.
- A settings file that couldn't be written to its end is deleted, not left half.

## v0.21.5 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, a made-up Paperless-ngx server on a computer that answers like version 2.18 or 3.6, and made-up documents; no crash was logged. **Uploads without an answer** were looked for first: one that the server had as a document (2.18, its clock ten minutes ahead) and one that it had as a task (3.6, ten minutes behind) weren't sent again; one that both refused as a duplicate said so; one that surely wasn't there was sent again once, also after the app had been ended while it was looking; and when the account may not see the tasks, it said that it isn't known, and only "Send again" sent it. An app ended in the middle of a 60 MB file looked first and then sent it again once, about 100 seconds later. Of two files with the same name, one after the other and the second without an answer, each was sent once. A 503 was tried again after half a minute. **Notes:** one was saved; one that arrived without an answer was found in the list and not sent again; and the text stayed in its field when the server refused it and when it never arrived. In 0.21.4 the text was gone in both cases. **App lock:** updating from 0.21.4 with the lock on kept the sign-in; a wrong PIN; turning the lock off and on again, also with Cancel and Back tapped while it was being saved; and typing four digits, turning the phone and finishing the PIN, in Dutch and German with large text. **Looks:** every tab, the profile and the settings in the light theme and with large and the largest text, and the first page in Dutch, German and French. It opens as fast as 0.21.4: 0.27 against 0.28 seconds in one series of nine starts, 0.34 against 0.38 in another. **Only read in the code, not tried:** notes that can't be read, the message after saving a scan as a PDF, the secure storage not answering, settings that can't be read, and the longer texts in the settings, which were changed after these tests. **Not tried either:** a real server, the fingerprint, and "Forgot PIN?" beyond its question.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **An upload without an answer isn't sent a second time blindly.** When the connection broke after the whole file had been sent, PaperCtrl sent it again a moment later, although Paperless may have had it already. Paperless 3 then makes a second document of it. PaperCtrl now looks first: for a document with the same contents, and for the upload in Paperless' list of tasks. If it is there, PaperCtrl follows it. If it surely isn't, it is sent again. If that can't be told, it stays in the queue with "It isn't known whether this arrived", and only "Send again" sends it. The same goes for an upload that was cut off because the app was closed.
- **A note stays in its field until it is saved.** Before, the text was gone when the server refused it or didn't answer. After no answer, PaperCtrl looks whether the note arrived.
- Notes that can't be read are no longer shown as "no notes".
- When the phone's secure storage doesn't answer for a moment while you turn the lock off, the lock stays on. Before, a sign-in could be left behind that could never be opened again. This was found by reading the code, never seen.
- The message after saving a scan as a PDF is short enough to be read whole.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- With the phone on its side, the PIN keys are beside the title. Before, some or all of them were below the edge of the screen.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- After a wrong PIN, some of the keys you had pressed lost their background.
- When your settings can't be read, saving them to a file says so and leaves no empty file behind. PaperCtrl says so at once; before, it kept waiting without a word.
- With large text, long texts in the settings are no longer cut off with dots.

## v0.21.4 (2026-12-26)

Checked before this release was published, with test builds shrunk like the released ones and a made-up Paperless-ngx server and made-up documents on a computer that closes a connection after one second without a request; no crash was logged. **On a Samsung Galaxy S9:** after updating from 0.21.3 with the app lock on, the PIN and the sign-in were kept, also after a restart. A note, added three seconds after the last request, reached the server once. When the server refused it, or took it without an answer, it also went out once, and PaperCtrl said the first, or that it isn't known. A document uploaded after the same pause arrived once. One that the server refused, or took without an answer, stayed in the queue and was sent again about half a minute later. The inbox, the documents, the scan page and the Organise page were opened, and the app lock was turned off and on again. **On an Android emulator:** the same, but the two messages weren't looked at, and the uploads weren't tried because they wait there for a network that it doesn't have. There, none of three notes sent this way with 0.21.3 arrived. Also the first page in Dutch, German and French, and the pages with large text and in the light theme. **Not tried:** a real server and the fingerprint.

### Fixed
- **A change no longer fails because the server closed an idle connection.** Many servers close a connection after a few seconds without a request. The next change could then be sent on it and never arrive, and PaperCtrl showed an error although the server was there. Every change now gets a new connection, and still goes out once. A document in the upload queue is still sent again after an error.

## v0.21.3 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Paperless-ngx server and made-up documents. A build like the released one, updated from 0.21.2 with the app lock on: the PIN and the sign-in were kept, also after a restart, a wrong PIN was refused, and the lock turned off and on again. In a second one, a server that sends a deletion on to another address: the document stayed and PaperCtrl said that it wasn't carried out; an ordinary deletion worked. A test build with a made-up confirmation instead of the phone's screen lock: with a damaged lock file the PIN still worked; with damaged settings PaperCtrl said so, and Try again brought the server back once the file could be read; a damaged list of servers came back from its copy, with the sign-in; "Forgot PIN?" removed the server, its sign-in and the lock. Not tried on a phone: turning the lock off or saving settings with full storage, both copies of the lock file damaged, "Start over", "Forgot PIN?" with a waiting upload or something that can't be deleted, and the fingerprint with this version.

### Fixed
- **Documents waiting to be sent, and scanned pages, come back when their list is damaged.** Before, the files stayed on the phone but PaperCtrl no longer showed them. Nothing is sent by itself: each waiting document says that its details were lost and to which server Retry sends it.
- An upload whose server is missing from a damaged list is no longer deleted with it.
- **Damaged settings no longer count as none.** The servers are in the same file as the settings. When it couldn't be read, PaperCtrl could close at the start or look signed out with the standard settings. Now it says so, changes nothing, and lets you try again or start over. Until then "Hide in screenshots" and "Hide in recent apps" count as on. A file that is only unreadable for a moment is tried again by itself.
- **"Forgot PIN?" only takes the lock off once everything behind it is deleted.** When a waiting document, a scanned page or a kept document couldn't be deleted, the lock went off anyway. Now PaperCtrl says so and stays locked, and you can try again.
- The last good list of servers is also kept in a copy. When the settings file is damaged or cut off, they come back from it, with their sign-ins as encrypted as before.
- **A change that Paperless sends on to another address is no longer taken for done.** Deleting something, or sending an e-mail, was then answered with "ok" although nothing had happened. PaperCtrl now says that it wasn't carried out.

### Security
- **The app lock only goes off once that is saved.** On a phone with full storage, turning it off could delete its keys although "off" wasn't saved, and at the next start no PIN opened the lock any more. Now the lock stays on, your PIN keeps working, and PaperCtrl says so.
- **A damaged lock file no longer opens the app.** Android reads such a file as an empty one, so PaperCtrl took it for "no app lock". The lock is now saved in two places with a checksum. If one is damaged, the other counts and your PIN keeps working. If both are, the app stays locked.

## v0.21.2 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Paperless-ngx server and a made-up document. With a server that takes a change and then closes the connection without an answer, one tap on Send in 0.21.1 reached the server three times as an e-mail; in this version once. Removing a page without an answer: sent once, the document was loaded again, and doing it once more right away was refused. A document that changed on the server while its pages were on the screen: nothing was sent, and the new pages were shown. An ordinary removal and an ordinary e-mail worked. A build like the released one, updated from 0.21.1 with the app lock on: the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused. Not tried on a phone: splitting a document, full storage (checked by reading the code only), a damaged list of servers (automatic tests only), uploads without an answer (they are tried again by themselves, as before), a real Paperless-ngx server, and the new messages in Dutch, German and French.

### Fixed
- **A change is sent to the server once.** When the connection ended before the answer, PaperCtrl could send the same change again by itself, and an e-mail could go out more than once. It now says that no answer came and that the change may have been made, so you can check first.
- **Pages are only removed from, or split off, the document you were shown.** PaperCtrl now loads the document again just before sending the change. If its pages changed meanwhile, nothing is sent and you see the new pages. After a change without an answer, the next one is refused for up to two minutes, so that shifted page numbers can't remove the wrong pages.
- When the phone's storage is full, a change to the settings or servers is refused with a message and everything stays as it was saved.
- A damaged list of servers is also kept when the first try to copy it failed.

## v0.21.1 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Paperless-ngx server. A build like the released one, updated from 0.21.0 with the app lock on: the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused. A test build with made-up failures of the secure keys and a made-up fingerprint: with the PIN's key failing, nothing on the phone changed, and the PIN worked again once the key did; the fingerprint opened the lock and a new PIN was chosen; with the fingerprint failing too, the reset kept the server and the files, and after a restart the new PIN opened the app; PaperCtrl then said that the saved sign-in can't be opened, and signing in again worked with only the password typed. With the storage only not answering, the PIN wasn't counted as wrong, and PaperCtrl said that you aren't signed out and signed in by itself once the storage answered. A note shared to PaperCtrl while the server couldn't be reached stayed in the upload queue while its key didn't answer and while its key was gone; the Scan page said so, and the note was uploaded after the key came back. Not tried with PaperCtrl: a server with addresses that lead nowhere, the message for a sign-in that can't be saved, a phone that really lost its key, a real fingerprint, the reset with a real screen lock, a real Paperless-ngx server, scanned pages and documents kept on the phone that can't be opened, a save that fails because the phone can't replace a file, and the new pages in Dutch, German and French.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. PaperCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep everything but the saved token. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- **A saved sign-in that can't be opened no longer looks like signed out.** PaperCtrl says what happened, keeps it exactly as it was saved, and tries again by itself. You can also sign in again; the address and name are filled in.
- **Documents waiting to be sent, and scanned pages, stay when their list can't be opened.** Before, such a list looked empty and the files waiting in it could be deleted. They come back when it opens again, and uploads wait instead of failing.
- When the phone's secure storage can't save your sign-in, PaperCtrl says so instead of giving a technical or general error.
- When a server has several addresses and the first ones lead nowhere, which can happen with a VPN, PaperCtrl tries them side by side instead of waiting for one after the other.

### Security
- New keys for the PIN and your token are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- Without a key, waiting uploads, scans and the offline lists are not saved, and never saved unencrypted.
- A key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v0.21.0 (2026-12-22)

Checked on a phone (Android 16) against a stand-in for a Paperless-ngx server with made-up documents: the update from 0.20.2 while signed in; the four tabs, a document, Settings, the tag list and the upload queue in dark and light, in the four languages, at large text and sideways. Not checked on the phone this time: scanning with the camera, uploads, push, the app lock.

### New
- **Choose the theme.** Settings → Appearance → Theme: Follow system (as before), Light or Dark. Android applies it to the whole app, including the share screen and the lock screen. The choice is part of the settings backup.
- **Tap the tab you are on to go back to the top.** Inbox, Documents and Organise scroll back to the top (your search and filters stay); Scan too when it is long enough to scroll.

### Changed
- **Plain HTTP only on your own network.** A new server on an `http://` address is accepted only when it is on your home network or VPN; for a server on the internet PaperCtrl now asks for `https://` and says why. A server you added earlier keeps working, with a clear warning on your profile page.
- **The keyboard is asked not to learn what you type** in PaperCtrl (searches, addresses, notes), as in the other Ctrl apps.
- **Smaller download**: about 0.4 MB less (7.0 MB), by leaving out the libraries' texts in languages the app does not have.

### Fixed
- **Turning the phone keeps the page as it was.** Sideways the app switches to the side bar, and every page started over: a document jumped back to Preview, lists to the top, and text you were typing in a field was gone.
- **The Documents tab has its title**, like Inbox, Scan and Organise, so its content starts at the same height.
- **The name of the selected tab** no longer disappears for good after it didn't fit once (large text, rotating the phone).
- **Large text and long languages:** the two labels above the big number (for example "To sort" and "Inbox tags") go on two lines instead of one pushing the other out; the labels under the numbers on Organise shrink instead of being cut ("ÉTIQUE…"); "Searchable PDF / Original" and the other two-part switches keep both halves the same height.
- **Side bar (sideways and tablets):** tab names have room at the sides and the app's name is no longer shown twice.

### Security
- Release builds are now also signed with APK signature scheme v3 (same key; updates install as before), and every build checks its permission list, its libraries against known vulnerabilities, and that nothing is written to the system log.
- The address examples in the app and README are made-up ones.

## v0.20.2 (2026-12-16)

Checked on a phone (Android 17): the first-run setup screen at large text and display size and in landscape. Without a test server for it, the rest was checked against the code and with the unit tests, not on the phone.

### Fixed
- **No "save password?" prompts for tokens and PDF passwords.** Other apps' autofill services are no longer offered the API token or a document's PDF password to save as if it were a login.
- **A notification, shortcut or link is taken once.** PaperCtrl took the intent it was opened with again when it was recreated (after a change of language or text size, or when coming back after Android closed it in the background), and could ignore one that arrived after Android had ended it; each is now taken exactly once.
- **Large text and display size: every tab fits.** The selected tab's label now gives way (it is left out when it doesn't fit whole) instead of pushing the last tab out of the bar; the bar no longer adds a second side margin. The tab keeps its name for TalkBack.
- **Settings switches show their whole explanation** instead of cutting it after three lines.
- **Empty and error messages stay clear of the tab bar** and scroll when they don't fit (large text, landscape).
- **Landscape: nothing sits under the navigation buttons or the camera cutout.** The background still runs edge to edge.

### Documentation
- README: PaperCtrl bundles no fonts (it uses your phone's), so the font licence note and the unused licence files are gone.

## v0.20.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.20.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** A scanned page that is completely blank gets a raised-eyebrow label in the page overview.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.19.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.18.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn stack of documents on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own violet, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.17.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.17.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.17.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.16.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "PaperCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.15.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in PaperCtrl's own colour.

## v0.15.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets PaperCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "PaperCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v0.14.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** PaperCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** PaperCtrl's accent is now violet instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint violet glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.13.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The share-link bundles screen no longer keeps asking the server every 4 seconds without end.** While a bundle was still being prepared, the screen checked again every 4 seconds for as long as it was open, also with PaperCtrl in the background, and forever if Paperless never finished it (for example with its worker stopped). It now only checks while the screen is actually on show, waits a little longer each time (4 s, 8 s, 16 s… up to once a minute), and stops after about 10 minutes or at the first error. Pull down to refresh, **Retry**, or rebuilding/deleting a bundle starts the checks again. The 30-second live updates of the lists and documents are unchanged.

### Security

- **Decrypted copies of documents kept offline no longer stay in the cache.** Opening a kept-offline document decrypts it into a temporary file so it can be shown. With the app lock off, that plain copy stayed in PaperCtrl's cache until the next app start, which could be days. It's now deleted as soon as you leave the document's screen (it's decrypted again the next time you open it). Documents on the phone stay encrypted as before.
- **"Forgot PIN?" now asks for your phone's own screen lock first.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on PaperCtrl's lock screen and reset it. Now, if your phone has a screen lock (PIN, pattern, password, or a strong fingerprint), PaperCtrl asks for it before it removes anything; cancelling leaves everything as it was. The dialog says so. If your phone has no screen lock, it works as before (you only confirm the dialog).

## v0.13.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **A document's History tab now speaks your language.** Each entry started with Paperless' own English action word ("Create", "Update"), the changed fields showed Paperless' internal names ("document_type", "archive_serial_number"), and tag changes read "add Invoice" / "remove Bank". The action now shows as Created, Changed or Deleted, the usual fields (title, correspondent, document type, storage path, tags, date, ASN) use the same names as the upload screen, and tag changes read "Invoice added" / "Bank removed", all in English, Dutch, French or German. Fields the app has no name for still show as Paperless names them.

## v0.13.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **PaperCtrl in French and German, following the phone's language.** On a phone set to French or German every screen, notification and message is now in that language (French with the polite "vous", German with the informal "du"); Dutch stays Dutch and any other language gets English. PaperCtrl now also tells Android which languages it has, so Android's per-app language setting (Settings > Apps > PaperCtrl > Language) lists English, Dutch, French and German. As in Dutch, technical names (Paperless-ngx, ntfy, ASN, the names of Paperless' own workflow options such as Document Added and Send as JSON) stay as they are, and text that comes from your server stays in the server's language. The translation has not been read on a phone yet.

## v0.12.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Failed imports.** Organise has a new **Failed imports** screen: every file Paperless tried to add and couldn't, with the file's name, the date and Paperless' own explanation (which you can select and copy). When the reason is that the file is a duplicate, a button opens the document it duplicates. Dismiss one, or all of them after a confirmation; dismissing takes them off the list in the Paperless web app too and deletes nothing. Pull down to refresh.
- **Document versions (Paperless-ngx 3).** A document's menu has **Versions**: the list of every version of its file, newest first. Tap one to look at it in the preview (a line above the preview says which version you see, with a button back to the current one), give a version a label, delete a version that isn't the first file (after a confirmation: it is deleted for good, not moved to the trash), or upload a file from your phone as a new version, with an optional label. PaperCtrl waits for Paperless to finish reading the new file and then shows it.
- **Share-link bundles (Paperless-ngx 3).** Select documents in the Documents tab and choose **Share as one link** from the menu: pick when the link expires and whether it holds the searchable PDFs or the original files. The link is copied right away; Paperless builds the zip file in the background and the link starts working when it's ready. Organise has a new **Share-link bundles** screen that lists your bundles with their state, size and expiry, where you copy or share a link, have a bundle built again or revoke it (after a confirmation). While a bundle is being prepared that screen checks again every few seconds.
- **Remove a PDF's password (Paperless-ngx 3).** A PDF's menu has **Remove password**: type the PDF's password and Paperless saves a copy without one as a new version of the document. The password is sent to your own server for this and isn't kept on the phone. PaperCtrl says so when the password was wrong or the PDF had no password.
- **E-mail a document through your server.** A document's menu has **E-mail from Paperless**: recipients, subject, message and the searchable PDF or the original file. Your Paperless server sends it from its own mail account; no mail app on the phone is involved. When the server says e-mail isn't set up, the sheet tells you and the Send button stays off.
- **Save a scan as a PDF on the phone, without uploading.** The scan review screen has a save button in the top bar that writes the pages as one PDF to Downloads/PaperCtrl, at the PDF quality from Settings. Nothing is uploaded and the pages stay in the scanner, so you can still upload or discard them afterwards.
- **Global search.** While you type in the Documents tab, a second row shows what Paperless' own global search finds by name: tags, correspondents, document types, storage paths, custom fields, saved views and documents by title. Tap a label or saved view to see its documents, or a document to open it.
- **Filter on duplicates (Paperless-ngx 3.2) and on barcodes (Paperless-ngx 3.3).** The filter sheet has **Only documents with duplicates** (the same file is stored as another document too) and **Barcode contains**, which finds documents by the contents of their barcodes and QR codes when your server stores those. Both only show when your server's version has them.
- **Keep documents on the phone for offline reading.** A document's menu has **Keep on this phone**. The file (the searchable PDF when there is one), its details and its text are saved on the phone, always encrypted with the key held by the phone's secure hardware; if the phone can't encrypt it, it isn't kept. Files over 32 MB aren't kept. When your server can't be reached, opening a kept document shows the saved copy, read-only, with a line saying when it was saved and a Retry button. A kept copy is saved again when you open a document that changed on the server. Organise has a **Kept on this phone** screen with every kept document and a button to take one off the phone, and the Documents tab offers it when the server can't be reached. Removing a server from the app removes its kept documents too.
- **Live updates.** While the Inbox, the Documents list or a document is on screen, PaperCtrl asks your server again every 30 seconds and shows what changed without pulling down: new and changed documents in the lists, changes made elsewhere in an open document (never while you have unsaved edits there). It stops as soon as the screen is left or the app goes to the background. A switch in Settings turns it off. Paperless has a live channel of its own, but it only accepts a browser login and not the API token the app holds, so PaperCtrl checks instead of being told; changes show within half a minute rather than at once.
- **Back up and restore settings.** Settings has **Export settings** and **Import settings**. The file holds PaperCtrl's own settings only (notifications, live updates, the two hide switches, PDF quality, automatic capture, the scan filter and list or grid); servers, logins, tokens, confirmed certificates, the app lock and its PIN, the ntfy set-up, uploads, scans and kept documents are never in it. Before anything is imported you see each setting that would change, from what to what, and confirm. An import never turns "Hide in screenshots" or "Hide in recent apps" off and can't touch the app lock.
- **PaperCtrl in Dutch.** The app now follows your phone's language: on a phone set to Dutch every screen, notification and message is in Dutch (Belgian Dutch, informal), and in English otherwise. There is no language switch inside the app; Android's own per-app language setting works too. Technical names (Paperless-ngx, ntfy, ASN, the names of Paperless' own workflow options) stay as they are. Text that comes from your server, such as Paperless' error explanations, stays in the server's language.

## v0.11.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** PaperCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **Document lists do a little less work per row while scrolling.** Every thumbnail in the Documents list and grid, the Inbox, the Organise lists and the document picker used to watch the signed-in server by itself, so each row that scrolled into view started its own watcher just to work out the thumbnail's address. The server is now handed down once from the top of the app to all rows, and a row's thumbnail address is worked out once instead of every time the row is redrawn. Thumbnails, where they come from and when they load are unchanged. (Where nothing hands the server down, a thumbnail still watches it itself, as before.)
- **The Inbox tells the list which rows are alike.** The count card at the top and the document rows are now marked as two different kinds of row, so a document row that scrolls in reuses another document row's layout rather than possibly the card's. Nothing looks different.
- **Newer build tools and libraries; nothing changes in how PaperCtrl looks or works.** PaperCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines-android 1.10.2 → 1.11.0. Every other library stays at the version it had. No library was added, and CI still checks that no Google Play services, Firebase, ML Kit, Play Core or Tink is in the app.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions PaperCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. PaperCtrl's own keep rules are unchanged. The newer R8 has stricter defaults than the old one, so the release build needs a check on a phone before the next version is published.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. The app itself is unchanged by this. The release step of the new workflow has not run yet for PaperCtrl: it runs for the first time with the next version.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache, and the Gradle plugin portal is no longer a plugin source.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (found on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the code scan start from a clean Gradle home (a build takes a minute or two longer), and `settings.gradle.kts` lists only Google's Maven and Maven Central for plugins. Dependency verification itself is unchanged and as strict as before. Nothing in the app changed.

## v0.10.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **What waits on the phone is now encrypted at rest.** PaperCtrl now encrypts these files in its private storage with AES-256-GCM, using a key of its own (the "data key"):
  - **the upload queue list** (`queue.json`: the file names, titles, dates, tags and other details of everything waiting to be uploaded or recently uploaded). Until now this was an ordinary text file;
  - **the files waiting in the upload queue**, when a file is 16 MB or smaller (a scan of a few dozen pages is). They are decrypted in memory only at the moment they're sent to your server;
  - **the pages of a scan you haven't uploaded yet** (the photos of each page) and the small processed previews of them. They are decrypted in memory to show, edit and turn into the PDF;
  - **the offline copies of the first page of Documents and the Inbox** (document titles, dates and label numbers; never contents).
- **The data key** is 32 random bytes kept in the file `data.key` in PaperCtrl's private storage, itself encrypted by a key in the phone's secure hardware (Android Keystore, in the StrongBox chip when the phone has one) that can't be exported. It needs no PIN or fingerprint, so uploads keep running in the background as before. It is separate from the keys that protect your server logins and the app lock, which are unchanged.
- **What this protects, and what it doesn't.** Someone who copies PaperCtrl's files off the phone (a backup of the app's data, forensic tools, a rooted phone's file manager) gets unreadable files without the key in the phone's secure hardware. It doesn't protect against someone who can use the unlocked app, or against software that already controls the running app: while PaperCtrl runs, the data key is in its memory, also while the app lock is showing. It works the same with the app lock on or off.
- **Deliberately not encrypted, and why:**
  - **Documents you're viewing** (the temporary copies in the cache folder). Android's PDF renderer needs a real file it can jump around in, and Share, "Open with" and Save to Downloads hand a real file to another app. As before, these copies are deleted every time PaperCtrl starts, when a server is removed and, with the app lock on, every time PaperCtrl locks.
  - **Files larger than 16 MB waiting in the upload queue.** Encrypting a file this way means holding all of it in memory, which a large shared file (up to 1 GB is accepted) would not survive. Such files wait as ordinary files in private storage, as before, and are deleted once Paperless has them.
  - **Files being prepared** while the Share screen is open or a scan is being turned into a PDF, and the photo the camera has just taken: they exist for moments and are removed (or moved into the queue and encrypted there) right away.
  - **Settings**, including the list of your servers (names and addresses; the API tokens in it were already encrypted and still are), the ntfy push registration, and the page order, crop corners and filter of an unfinished scan (no page content).
  - **WorkManager's own job list** (it only holds random item numbers).
- **Moving to encrypted files loses nothing.** The first time this version starts, each existing file is encrypted like this: an encrypted copy is written next to it and flushed to storage, read back, decrypted and compared byte for byte with the original, and only then put in the original's place in a single step. If anything fails, the original stays and is used as before, and PaperCtrl tries again the next time it starts. If the app is killed halfway, each file is either still the original or already the encrypted copy, never half of one. PaperCtrl reads both kinds of file from now on. On a phone where the secure hardware can't make the key, everything simply stays as it was.
- **If the key is ever lost** (for example when the app's data is restored onto another phone, or the phone's secure storage is reset), PaperCtrl does not delete or overwrite anything. The Scan tab shows **"Can't open what's waiting on this phone"** with two choices: **Try again**, and **Start empty**, which moves what can't be opened aside inside PaperCtrl's private storage (it is kept, not deleted, but PaperCtrl can't show or upload it any more) and starts with an empty queue and scan. Until you choose, nothing new can be scanned or queued, and Share to PaperCtrl says it couldn't prepare the files. Browsing, searching and editing documents on your server keeps working throughout. Offline list copies that can't be opened are simply fetched again. A single queued file that can't be decrypted is marked as failed with an explanation and kept.
- **No going back to an older version without losing what's waiting.** PaperCtrl 0.9.0 and older can't read the encrypted files: an older version would show an empty upload queue and could delete the waiting files as leftovers, and couldn't show or upload the pages of an unfinished scan. Before installing an older version, let the queue finish uploading and upload or discard any unfinished scan. Nothing on your Paperless server is affected either way.

### Changed

- **The upload queue is read in the background when the app starts** (it has to be decrypted first). For a moment after starting, the Scan tab and the queue screen show no count rather than "Nothing waiting". Uploads wait for that moment too and then carry on as before.
- **Previews of scanned pages are shown from memory** instead of from a file, because the files are encrypted now. They look the same.

## v0.9.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The home screen widget is gone.** The "Scan to Paperless" widget with the Scan button and the inbox count has been removed, together with the background job that refreshed its count every few hours. If you had the widget on your home screen, Android removes it (or shows it as unavailable) after the update; an earlier version's refresh job is cancelled the next time you open PaperCtrl.
- **The Quick Settings tile is gone.** The "Scan to Paperless" tile has been removed. To start a scan in one tap, long-press the PaperCtrl icon and use the **Scan** shortcut, which is unchanged (so are the **Inbox** and **Search** shortcuts).
- PaperCtrl no longer includes the Glance widget library.

### Changed

- **PDFs scroll more smoothly and use less memory.** While you read at normal size, each page is now drawn at the width of the screen instead of twice that, which takes about a quarter of the memory, so several pages stay ready and scrolling back doesn't draw them again. As soon as you zoom in, the pages on screen are drawn again at the same resolution as before, so zoomed text is exactly as sharp as it was; for a moment after zooming you may see the page sharpen.
- **Opening a PDF no longer holds up the app.** The file is opened and its page sizes are read in the background (you see a small spinner for that moment), instead of on the thread that draws the screen.
- **PaperCtrl starts a little faster.** The upload queue, an unfinished scan and the folders for viewed documents are now read from storage in the background when the app starts instead of before the first screen is drawn. Unfinished uploads still continue on their own.
- **Lists stay responsive while the offline copy is saved.** The first page of Documents and the Inbox that's kept for offline use is written and read in the background.
- **Tag, correspondent, type and storage path names in lists are looked up faster**, which helps on servers with many tags.
- **A push message from Paperless is handled in the background**, so a notification that arrives while PaperCtrl isn't running no longer waits on the main thread for your settings to load.

### Security

- **Fewer ways in from other apps.** With the widget and the tile removed, PaperCtrl's only parts other apps can reach are the launcher, Share to PaperCtrl and push from the ntfy app.
- Locking after the lock timeout while PaperCtrl is in the background works as before: the login is closed and viewed documents are deleted once the chosen time has passed, without waiting for you to open the app.

## v0.8.0 (2026-11-13)

The scanner now runs on PaperCtrl's own image code, which makes the download about 25 MB smaller.

### Changed

- **PaperCtrl's own scanner engine.** Finding the page's edges, straightening it and the four filters are now done by PaperCtrl's own on-device code instead of the large OpenCV library. The scanner works the same way: the live outline while you aim, auto-capture when the page is steady, draggable corners, rotation, multi-page PDFs and **Add from gallery**. The download goes from about 34 MB to about 8 MB.
- **Edge detection looks for the paper two ways**: by its outline and by how much lighter it is than what it lies on, and keeps the shape that looks most like a sheet of paper seen at an angle. If a page isn't found, drag the corners as before.
- **Enhanced** evens out shadows and the paper's tint before boosting the contrast, and **Black and white** compares each spot with its surroundings, so shadows don't turn into black patches. Pages may look slightly different from the same filters in 0.7.

## v0.7.10 (2026-11-13)

### Security

- **Saved logins are protected by the phone's secure chip where it has one.** On a fresh install (or after clearing PaperCtrl's data), the key that encrypts your API tokens is now created in the phone's StrongBox secure element when the phone has one, and in the normal Android Keystore otherwise. If you already use PaperCtrl nothing changes for you: your existing key keeps working and you stay signed in.

### Project

- The Gradle wrapper download is now checked against its published SHA-256 checksum before a build runs.

## 0.7.9

### Fixed

- **The share screen is readable in the dark theme.** When you share a file to PaperCtrl from another app, the title and the file names were drawn in black on the dark background. Text now takes its colour from the theme everywhere in the app.

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters PaperCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## 0.7.8

PaperCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so PaperCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## 0.7.7

Password managers work on the server setup screen again.

### Fixed

- Password managers can fill the server setup screen (address, username, password or token) again. 0.7.6 hid it from every app that reads the screen through accessibility, which also blocked password managers that fill that way; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off the server setup screen, and screen readers such as TalkBack keep working everywhere.

## 0.7.6

More protection for the PIN screen and for what other apps hand to PaperCtrl. PaperCtrl works exactly as before.

### Security

- **No floating windows over the PIN screen.** While the lock screen, choosing or changing the app PIN, signing in to a server or a "can't be undone" confirmation (Forgot PIN, delete, empty the trash, remove a server) is showing, other apps' floating windows such as chat heads and "draw over other apps" overlays are hidden, so no app can cover or imitate these screens to trick a tap or watch your PIN. They come back as soon as the screen closes, and other screens aren't affected (Android 12+, no prompt).
- **The PIN and sign-in screens are hidden from apps that read the screen.** On Android 14+, apps that use Android's accessibility features to read other apps' screens can't see the lock, PIN or sign-in screens with your password or API token. Real accessibility tools such as screen readers still work there.
- **Shared files must really belong to the app sharing them.** On Android 15+, Android itself now refuses a share to PaperCtrl when the sending app passes along a file it isn't allowed to open itself, so another app can't use PaperCtrl to upload files it has no access to. Sharing from your files app, gallery, mail or browser works as before.
- **Stricter requests from other apps.** On Android 16+, other apps can only open PaperCtrl with the requests it declares (opening the app, sharing to it, the widget, the quick settings tile and push from your UnifiedPush app), not with made-up requests aimed directly at its parts. The Scan, Inbox and Search app shortcuts now use their own declared action.

### Project

- **Checked downloads:** every library and plugin the build downloads is now checked against its recorded SHA-256 checksum, and the build stops if one doesn't match.
- **README:** a "Check a download" note (the APK's SHA-256 in the release notes and `gh attestation verify`), the new permission in the permissions table, and how to update the dependency checksums when building from source.

## Project updates (2026-11-05)

### Project

- **Releases can be checked against this repo.** From the next release on, the release notes list the APK's SHA-256 checksum, and each APK gets a signed build provenance attestation from GitHub: `gh attestation verify <apk> -R VoidedKN0X/PaperCtrl` shows it was built by this repo's build workflow from the tagged commit. The release is now published with GitHub's own `gh` tool instead of a third-party action.
- **Least privilege in CI:** every workflow starts with no permissions, and each job gets only what it needs. Only the job that publishes a release can write to the repo, and only it can create attestations.
- **Workflow security check:** a new workflow runs zizmor, a security linter for GitHub Actions, on every change to the workflows. zizmor is installed at one pinned version, checked against its published file hashes.
- **Code scanning:** GitHub's CodeQL analyses the Kotlin code weekly and on every app change; results go to the repo's Security tab and never block a release.
- **Dependency verification:** a new, manually started workflow records the SHA-256 checksum of every library and plugin the build downloads, so the build can refuse anything that doesn't match. No app changes, so no new version.

## 0.7.5

Privacy fixes for the widget and push notifications while the app lock is on. PaperCtrl works exactly as before, including plain HTTP to your own Paperless server on your home network or over Tailscale.

### Security

- **The widget no longer shows your inbox count while PaperCtrl is locked.** With the app lock on, the home screen widget now says "PaperCtrl is locked" instead of how many documents wait in your inbox, until you unlock the app. It switches as soon as PaperCtrl locks, also when you chose to lock after 1, 5 or 15 minutes or 1 hour away, and switches back when you unlock. The Scan button stays and opens PaperCtrl behind the lock screen as before.
- **Push notifications no longer use the pushed text as their title while the app lock is on.** Anyone who knows your ntfy topic can post to it. For an event PaperCtrl doesn't know (anything other than "added" or "updated"), the notification used the pushed event name as its title, even with the app lock on. With the lock on it now shows the plain "Paperless" title instead; with the lock off it shows the pushed name as before, cut to 60 characters.

### Fixed

- **Clearer message when a server redirects a request elsewhere.** When your server redirected an upload or a change to a different server, PaperCtrl refused to send it on (as before) but said the server couldn't be reached. It now says that the server redirected the request to another server and asks you to check the address.

## 0.7.4

A security and privacy check of the whole app and its repo. PaperCtrl works exactly as before.

### Security

- **Release builds no longer write debug or info messages to the phone's log**, from PaperCtrl or from the libraries it uses. PaperCtrl itself never logged your documents, server address or token, and now nothing from its libraries ends up there either.

### Project

- **Build checks:** every build now verifies that the Gradle wrapper is an official Gradle release, and checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library has made it into the app.
- **Repo:** Google service files are ignored by git, next to the signing keys that already were, so they can't be committed by accident.
- **README:** the permissions table now lists every permission the app has, including keeping the phone awake during an upload and picking uploads up again after a restart, the Privacy section says PaperCtrl is Google-free and has no update check, and the Ctrl series list has every app in the series, including CallCtrl, ClockCtrl, ContactCtrl, DateCtrl, LijnCtrl, MailCtrl, RecorderCtrl and TextCtrl.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## 0.7.3

Notifications keep document names private while the app lock is on, and "Forgot PIN?" now also clears an unfinished scan.

### Security

- **Notifications don't show document names while the app lock is on.** Until now, upload progress ("Sending …"), "Document added", "Upload failed" and push from Paperless through ntfy showed the file name, document title or correspondent in the notification shade whenever the phone itself was unlocked, even with PaperCtrl's app lock on. With the app lock on, these notifications now only show their title (for example "Document added" or "Upload failed"); tap one and unlock PaperCtrl to see which document it is. With the app lock off nothing changes, and the lock screen still only shows the title when you hide sensitive notification content in Android's settings.
- **"Forgot PIN?" also deletes an unfinished scan.** Resetting the app lock removed every server, its queued uploads and cached documents, but the pages of a scan you hadn't sent yet stayed on the phone, and showed up again in the scanner after the reset. They're now deleted too.

### Project

- New **SECURITY.md** that explains how to report a security problem privately, which versions get fixes, and the SHA-256 fingerprint of PaperCtrl's release key.
- New issue forms for **bug reports** and **feature requests**, with a link for reporting security problems privately instead of in a public issue.
- README: a clearer first install step (which file to tap on the Releases page), a new **Is it safe to install?** section (open source, built by GitHub Actions, signing key fingerprint, what each permission is for), a **How PaperCtrl is made** section, the full Ctrl series list, and a note that PaperCtrl isn't made by or affiliated with the Paperless-ngx project. The empty Screenshots section is gone.

## 0.7.2

### Fixed

- **Popup menus no longer show a grey box around them.** Menus used Android's default shadow, which was drawn as a grey, square-looking edge around the popup (most visible in light mode). They're now a flat Signal card: the card colour of the current theme (dark grey in dark mode, white in light mode), 16dp rounded corners, a thin card border and no shadow. Menu text uses the normal text colour, icons are grey, unavailable items are dimmed, and **Delete** stays red. Nothing else about the menus changed. This applies to:
  - the **⋮ menu on a document** (download, share, open with, open in browser, more like this, pages, reprocess, permissions, delete)
  - the **sort menu** on the Documents tab
  - the **more actions menu** when you've selected several documents (remove tags, storage path, download, rotate, merge, delete)

## 0.7.1

### Fixed

- **No more crash when closing PaperCtrl with the app lock on.** With **Lock again** set to "As soon as you leave", pressing Back on the first screen or swiping PaperCtrl away from recent apps locked the app while its screen was already closing, and the lock screen (or the fingerprint prompt) tried to open on that closing screen. PaperCtrl still locks straight away, and opens locked next time, but no longer shows the lock screen on a screen that is going away. The fingerprint prompt and the "Forgot PIN?" dialog are never opened on a closing screen either.
- **Closing the scanner while it takes a photo no longer crashes.** Leaving the camera (Back, the close button, or switching away) right as auto-capture or the shutter fired could make the finished photo arrive after the camera was gone. It's now quietly thrown away, together with its file, and live page outlines stop the moment the scanner closes. If the camera isn't ready when you tap the shutter, nothing happens instead of a crash.
- **A damaged PDF page no longer crashes the viewer or the page manager.** If Android can't open one page of a PDF, it's shown at A4 size instead of closing the app. The pages' preview images are also freed as soon as you leave a document or the page manager, so PaperCtrl uses less memory.
- **Sharing a document, sharing a share link and "Install ntfy" no longer crash** on a phone with no app that can take them (for example no browser): sharing a document says it didn't work, a new share link is still copied, and "Install ntfy" says it couldn't open the link.

### Security

- **Fewer ways in from other apps.** Two receivers that AndroidX libraries add for developer tools (WorkManager diagnostics and the baseline profile installer) are removed, so other apps can't send them commands. PaperCtrl's only open doors are now the launcher, Share to PaperCtrl, the widget, the quick settings tile and ntfy push (which checks its own secret token).

### Changed

- Internal cleanup: removed unused text left over from the old placeholder screens and the removed Appearance settings, and an unused library entry.

## 0.7.0

### New

- **Manage pages.** A PDF document's **⋮** menu has a new **Manage pages** item (when you're allowed to change the document). It shows every page as a thumbnail, drawn on the phone from the document's original file, so nothing extra is fetched from the server beyond the file itself.
  - **Select pages** by tapping them (an accent border and tick show what's selected), then **Left** / **Right** to rotate them, **Delete** to remove them, or **Split after** to start a new document after them. Tap **Done** to clear the selection, and the undo button in the top bar to start over.
  - **Move pages** by long-pressing one and dragging it to its new place.
  - **Splitting:** a scissors mark shows where each new document starts, and every page shows which document ("DOC 1", "DOC 2"…) it ends up in. The bottom bar counts the pages and documents you'll get.
  - **Save** asks first. Changes to one document are saved back to it; on Paperless-ngx 3 that's a new version of the document, with the old one kept in its version history. A split makes new documents with this document's title, tags and other details, and you can choose to **delete the original afterwards**.
  - **Following the result:** while Paperless works, the document shows "Paperless is working on the pages…". PaperCtrl watches Paperless' task list, then loads the changed document and its file again, or, after a split that deleted the original, goes back to the list and says how many documents were added. If Paperless reports a problem, its reason is shown. If it takes longer than five minutes, PaperCtrl tells you to look again later.
  - **Only what your server can do is offered.** Paperless-ngx 2.18 and later (including 3.x) can do everything above in one go. Older servers can delete pages and split documents, but not move or rotate single pages, and not delete pages and split in the same save; PaperCtrl hides what they can't do and says why.
- **Library statistics in Organise.** The top of the Organise tab now shows your library in the Ctrl style: an accent card with the number of documents you can see, the latest archive serial number (ASN), how many are in the inbox and how many characters of text Paperless has read. Below it, a card counts your tags, correspondents, document types and storage paths, with bars for the most common file types (PDF, JPEG, PNG…). It's read again each time you open the tab, and simply stays hidden when the server can't be reached.

### Changed

- **Viewed files are refreshed after a page change**, so the preview never shows the pages as they were before the edit.

## 0.6.0

### New

- **Light mode that follows the device theme.** PaperCtrl now switches between dark and light by itself, the moment you change your phone's dark theme setting (or when it switches on a schedule). There's still no theme setting in the app and no wallpaper colours: it simply follows the phone.
- **"Signal Light" colours:** a warm off-white background (#F5F5F1), white cards with a soft grey border, near-black text and grey secondary text. Hero cards, main buttons, the open tab, switches that are on and the PIN dots keep the same lavender accent fill with dark text as in dark mode. Accent-coloured text and icons (the slash in PAPER/CTRL, note counts, links, spinners, the fingerprint key, a field you're typing in) use a deeper purple (#6A3BDB) in light mode so they stay readable on white.

### Changed

- **Status and navigation bars follow the theme too:** they show the app background, with light icons in dark mode and dark icons in light mode. The window colour while PaperCtrl starts matches the theme as well, so there's no dark flash in light mode.
- **Every screen works in both themes:** inbox, documents (list and grid), document details, text, notes and history, filters, organise lists and editors, the upload queue, scan review and page editing, sharing to PaperCtrl, signing in, your profile, settings, ntfy, all sheets and dialogs, and the lock and PIN screens (white keys with a thin border in light mode).
- **Switches in light mode:** a light grey track with a grey knob when off; the accent track with a dark knob when on.
- **Progress bars in light mode:** a light grey track with a near-black fill (accent for the main progress).
- **Errors in light mode** use a deeper red (#D93636) that reads well on white.
- **Home screen widget:** now uses the Ctrl colours and follows the phone's dark or light setting, with an accent Scan button. It no longer takes its colours from the wallpaper.
- **Notifications** show the PaperCtrl accent colour on their icon, matching the theme.

### Not changed

- **The camera scanner stays dark in both themes**, so its buttons and hints stay clear over the live camera picture. The ASN barcode scanner stays dark for the same reason.
- **Document pages are still shown on white**, like paper, in both themes.

## 0.5.0

PaperCtrl has a new look: "Ctrl / Signal", the design every Ctrl app now shares. Everything works as before: the same screens, tabs, settings and features, only restyled.

### Changed

- **Dark only, with one purple accent.** The whole app uses a near-black background (#08080A), dark grey cards with a thin border, off-white text and a single lavender accent (#B48CFF) for whatever matters most. The status and navigation bars use the same background, edge to edge, with light icons.
- **New fonts.** All text is set in Space Grotesk; numbers, dates, document numbers, section labels and the wordmark use JetBrains Mono. Both fonts are bundled in the app (no font downloads, nothing from Google) and replace Manrope.
- **New top bar.** The main tabs show a **PAPER/CTRL** wordmark on the left (the slash in the accent colour) and your profile picture on the right: a rounded square with your initials and a small accent square while you're connected. Tapping it still opens your profile and settings. Other screens have a square back button and their title.
- **Floating bottom bar.** The tab bar is now a dark rounded bar floating above the bottom of the screen. The open tab is an accent block showing its icon and name; the other tabs show only their icon. Lists scroll clear of it. On tablets the side rail uses the same accent.
- **Inbox:** the number of documents to sort now sits in a large accent card at the top, with the swipe hint below it. Swiping a document right shows an accent background, swiping left a grey one.
- **Document lists:** plain rows separated by thin lines, each starting with the document number, date and ASN in mono, then the title and the correspondent and type. Note counts are in the accent colour. Grid view uses bordered dark cards.
- **Tags are small square chips**: 9dp rounded corners, the tag's own colour as a small square dot next to its name, instead of fully coloured round pills.
- **Scanner:** the shutter is now an accent rounded square with a camera icon, inside a ring that fills in the accent colour while auto-capture waits for a steady page. Flashlight, auto-capture and gallery buttons are dark rounded squares (accent when switched on), the hint is a dark mono label, and the page counter is an accent chip.
- **Scan tab:** a large accent card shows how many scanned pages are waiting (tap it to continue scanning); **Upload files** is a dark outlined button.
- **Switches:** every switch is a rounded-rectangle Ctrl switch: accent track with a dark knob when on, grey when off. TalkBack still reads them as switches.
- **Buttons, fields and progress:** main buttons are accent-filled with dark text and 18dp corners; secondary buttons are dark with a border. Text fields are dark with a border that turns accent when you type, and an accent cursor. Upload and download progress uses a slim bar.
- **Lock screen:** an accent lock badge, "VKNXWORKS · CTRL", a big **Locked** title, square PIN cells that fill in the accent colour, and a 3-column keypad of large rounded keys with mono digits. The fingerprint key (outlined in the accent) sits bottom-left when fingerprint unlock is on, and turns into **OK** once you've typed enough digits for a PIN of a different length; delete sits bottom-right. **Forgot PIN?** is below the keypad. How the lock works hasn't changed. The PIN set-up and change screens use the same keypad.
- **Profile (You) page:** an accent avatar with your initials, your name and the server address in mono, then cards for **Server**, **App** (Settings) and **About**. **Support PaperCtrl** is now an accent button at the bottom, above a "GOOGLE-FREE · TELEMETRY-FREE · ARM64" footer and the version line.
- **Settings and every grouped list** use dark cards with mono section labels (PRIVACY AND SECURITY, NOTIFICATIONS…) and thin lines between rows. The **Allow** button on the "Notifications are blocked" row is accent-filled.
- **Sheets and dialogs** (filters, details, choices, share links, confirmations, certificate check) are dark cards with 26dp corners and a thin border.
- **Organise lists** show each item's number in mono and its colour as a small square.
- **Signing in** shows the PAPER/CTRL wordmark and the new fields and buttons.
- Icons use the outlined style throughout.

### Removed

- **Theme** (Follow system / Dark / Light / Pure black) and **Use wallpaper colours** are gone from **Settings**, along with the whole Appearance section: PaperCtrl is always dark now. Your old choice is kept on the phone but no longer does anything.
- The frosted-glass blur behind the tab bar is gone, and with it the library that drew it, so the app is slightly smaller.

## 0.4.8

### Fixed

- **PaperCtrl now asks for permission to show notifications.** On Android 13 and later an app has to be allowed to show notifications, but PaperCtrl only asked when you shared a file to it. Scans uploaded from the app itself, the "Document added" and "Upload failed" notifications (both on from the start), the inbox reminder and ntfy pushes were all silently dropped on a fresh install, including the progress notification while an upload runs. PaperCtrl now asks once, by itself, as soon as you're signed in and the main screens show, and never nags again after that.
- **The notification switches tell the truth.** While notifications are blocked, **Document added**, **Upload failed**, the **Daily inbox reminder** and **Notifications from Paperless** (ntfy) no longer show "on". A **Notifications are blocked** row at the top of **Settings > Notifications** (and on the **Push from Paperless (ntfy)** screen) says so, with an **Allow** button: it shows Android's permission dialog while Android still offers it, and otherwise opens PaperCtrl's notification settings. Coming back from there updates the switches straight away.
- **Turning on a notification switch asks for the permission** when notifications are blocked, instead of switching on something that can't reach you.
- Showing Android's notification dialog or settings no longer locks the app when you come back to it.

## 0.4.7

### Fixed

- **Fingerprint unlock works again after you leave the app.** Once you'd left PaperCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while the app was still coming back on screen, and the phone dropped it without answering, which left PaperCtrl waiting for an answer that never came. Now the prompt only opens once PaperCtrl is fully back on screen, a prompt that never answered can't block the next one, and the lock screen offers your fingerprint again every time you come back to it, not just the first time after it locked. The same applies to the one-time check with your phone's screen lock for people updating from the old app lock.

## 0.4.6

### Security

- **Viewed documents are deleted when PaperCtrl locks**: with the app lock on, the documents you'd opened (and the copies made for sharing or **Open with**) stayed in PaperCtrl's private storage on the phone while it was locked, until the app restarted. They're now deleted the moment PaperCtrl locks, and a document that was open is downloaded again after you unlock.
- **Your server tokens are always sealed with the app lock**: if PaperCtrl was stopped in the split second between setting up the app lock and encrypting your server tokens with the PIN, they could stay encrypted with the Android Keystore only. PaperCtrl now checks every time you unlock and seals anything that was missed.

## 0.4.5

### Changed

- **All text is now in one place, ready for translations**: the last four messages that were still written into the code now come from the app's text file too. They read the same as before: "This address leads to a different Paperless server.", "The server didn't return a task for the upload." and, for a failed upload, "It is a duplicate of document #…".
- **Clearer message when an address keeps redirecting**: instead of "Something answered at this address, but not Paperless-ngx's API" followed by "Too many redirects", PaperCtrl now says the address keeps redirecting, so Paperless-ngx couldn't be reached, and to check the address.
- **README**: the App lock and privacy setting paths now start at your profile picture (tap your profile picture › Settings › Privacy and security)

## 0.4.4

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in **Settings > Privacy and security**, both off by default. **Hide in screenshots** makes screenshots and screen recordings show a blank screen (the recent-apps view too). **Hide in recent apps** only shows a blank card in the recent-apps view, so screenshots still work. They replace the single "Hide in screenshots and recent apps" (formerly "Block screenshots") switch: if you had turned that on, both new switches are on after the update, so nothing changes for you.
- **The recent-apps preview is no longer always blank.** Before, PaperCtrl always showed a blank card in recent apps; now it only does with **Hide in recent apps** on, or while the app lock is on (a preview would otherwise show your documents without the PIN). Turn on **Hide in recent apps** to keep the old behaviour. Sharing to PaperCtrl follows the same switches.
- Signing in and the lock and PIN screens are still always kept out of screenshots and recordings, whatever the switches say.

## 0.4.3

Settings now follow the same layout as the other Ctrl apps, and signing in and the lock screen are better protected.

### Changed

- **Settings are in the same order as in every Ctrl app:** Appearance first, then Notifications, then **Privacy and security** (renamed from Privacy: app lock, change app PIN, fingerprint unlock, lock again and hide in screenshots), then Scanning. Theme, wallpaper colours and the screenshot setting have icons like the other rows.
- **"Block screenshots" is now called "Hide in screenshots and recent apps"**, the same name as in the other Ctrl apps. It works as before: screenshots and screen recordings show a blank screen.
- **Clearer note about background work with the app lock on:** an upload that's already sending still finishes, while uploads that haven't started yet, the daily inbox reminder and the widget's inbox count wait until you unlock. Push from Paperless through ntfy keeps working.
- **Slightly smaller app:** two libraries that were no longer used are gone.

### Security

- **Signing in is always kept out of screenshots and screen recordings**, even with "Hide in screenshots and recent apps" off, because your password, API token or two-factor code is typed (and can be shown) there.
- **The lock screen and every PIN screen are kept out of screenshots and screen recordings**, in the app and when sharing to PaperCtrl, so a recording can't show the PIN being typed.
- **Copied share links and your push address are marked as sensitive:** Android's clipboard preview and keyboards with a clipboard history don't show or keep them.

## 0.4.2

### Security

- **Trips out of the app no longer skip the lock if you stay away.** Picking files, sharing, opening a document in another app and links to the browser still don't count as leaving the app, but if you don't come back within 5 minutes (or your "Lock again" time, if that's longer), PaperCtrl locks anyway. Before, such a trip never locked, however long you were gone.

## 0.4.1

The app lock now works the same way as in every other Ctrl app, with the strongest protection of the options compared.

### Changed

- **App lock now has its own PIN**, separate from your phone's screen lock. It needs at least 6 digits, and very obvious ones (like 111111 or 123456) are refused. Someone who knows or has seen your phone's PIN can't open PaperCtrl with it
- **Updating with the app lock already on**: the first time you open PaperCtrl, unlock once more with your fingerprint, face or screen lock as before, then choose your app PIN. This step can't be skipped. (If your phone has no screen lock any more, PaperCtrl goes straight to choosing the PIN)
- **Fingerprint unlock is optional** (**Settings > Privacy > Unlock with fingerprint**). It only accepts strong biometrics such as the fingerprint sensor, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is still needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock
- **Choose when the lock asks again** (**Settings > Privacy > Lock again**): as soon as you leave the app (the new default, instead of after 1 minute), after 1, 5 or 15 minutes, after 1 hour, or only when the app restarts
- **Picking files or pictures, sharing, opening a document in another app or the browser, and the camera settings no longer count as leaving the app**, so coming back from them doesn't ask for the PIN again. Going to the home screen or another app yourself still does
- **Change app PIN** is in Settings and asks for your current PIN first. Turning the app lock off also asks for the PIN
- **Sharing files to PaperCtrl now asks for the PIN too** when the app is locked, before anything can be queued
- **With the app lock on, uploads you started still finish in the background**: the key that decrypts the login is only kept until they're done. If PaperCtrl is closed before that, they wait ("Waiting for you to unlock PaperCtrl") and continue as soon as you unlock
- **With the app lock on, the daily inbox reminder and the widget's inbox count only update while PaperCtrl is unlocked**, because the login stays encrypted while it's locked. Settings says so under the app lock

### Security

- **Your server logins are encrypted with your PIN while PaperCtrl is locked.** The key that decrypts them only exists in memory while the app is unlocked (or while your uploads finish), and is wiped when it locks. A locked app, or a copy of its files, can't use your API tokens
- **The PIN can't be guessed off the phone.** It's never stored: it's stretched with 600,000 rounds of PBKDF2 and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying PaperCtrl's files to a computer isn't enough to try PINs there
- **Wrong PINs lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again with your PIN
- **The lock can no longer be skipped** on a phone whose screen lock was removed: before, the old lock let you in when the phone had no fingerprint, face or screen lock set up
- **Forgot your PIN?** The lock screen offers to remove every server from the phone, with its queued uploads and cached data. Because the PIN encrypts your logins, there's no way around it. Everything on your Paperless server stays

## 0.4.0

### Changed

- **Push from Paperless through ntfy only.** Push notifications now always come through the [ntfy](https://f-droid.org/packages/io.heckel.ntfy/) app; other push apps can no longer be picked, and the "Push app" choice is gone. When you turn on **Push from Paperless (ntfy)**, PaperCtrl gets its push address from ntfy by itself. If you used another push app, PaperCtrl cancels its registration there when you update and switches to ntfy if it's installed. Your push address then changes, so copy the new one from the push screen into the webhook URL of your Paperless workflow. Until ntfy is installed, push is off; PaperCtrl's own notifications (finished and failed uploads, the daily inbox reminder) keep working as before
- **"Install ntfy" button**: when ntfy isn't on your phone, the push screen says so and offers an Install ntfy button that opens ntfy on F-Droid. The screen checks again when you come back to it, and PaperCtrl then gets its push address from ntfy straight away
- **"ntfy temporarily unavailable"** is shown when ntfy reports that your ntfy server can't be reached for now. Your push address stays the same and notifications arrive again once the server is back
- If ntfy can't register PaperCtrl, a **Try again** row appears under the reason
- **ASN label reading** now uses zxing-cpp, an independent open-source barcode reader, instead of the previous reader library. It reads the same barcodes and QR codes as before, still entirely on your phone, and recognises labels held sideways or upside down

### Security

- PaperCtrl only takes push messages from the ntfy app: on Android 14 and newer, a push that Android reports as sent by any other app is ignored, on top of the secret token every push must carry

### Privacy

- **Google-free and de-Googled**: nothing from Google is left in PaperCtrl. The barcode reader library published by Google is replaced (see above), and the last mentions of Google are removed from the app's texts and setup notes, such as "without Google services" on the push screen. PaperCtrl still has no Google Play services, Firebase or other Google services, never contacts Google, and works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps)
- **README**: a "Google-free and de-Googled" statement, and the push setup steps now describe ntfy as the only push app

## 0.3.3

### Privacy

- **No more usage stats: PaperCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting and the one-time question. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. PaperCtrl now only talks to your own Paperless-ngx server, and to your ntfy server if you use push notifications.

### Changed

- **README**: a Screenshots section (screenshots are coming soon), and a link preview image (`.github/assets/social-preview.png`) with PaperCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere
- **README**: a Privacy section and a Telemetry-free badge replace the Usage stats section, and the link preview image has a Telemetry-free tag

## 0.3.2

### Changed
- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of the **You** page (tap your profile picture). Every Ctrl app now has the same four rows, in the same order, with the same wording and icons.
- **Report a bug** now sits right below **Support PaperCtrl** and explains what it's for: "Found a problem or have an idea? Open an issue on GitHub". It opens PaperCtrl's GitHub issues page.
- **Source code** now shows the repository address (github.com/VoidedKN0X/PaperCtrl) instead of "GitHub · GPL-3.0", and opens PaperCtrl's GitHub repository.
- **Licence** is a new row that opens the GNU General Public License v3.0, the licence PaperCtrl is released under.
- The heart on **Support PaperCtrl** is no longer red, matching the other rows and the other Ctrl apps.

## 0.3.1

### Changed
- **Support PaperCtrl** under **About** on the **You** page (tap your profile picture) opens VKNXWorks' GitHub Sponsors page. The last group on the **You** page is now headed **About**, and the support row reads "PaperCtrl is free and open source. Sponsor development on GitHub", the same as in the other Ctrl apps.

## 0.3.0

PaperCtrl no longer switches between your main and home-network address on its own: you choose which one it uses. It is also fully Google-free now.

### Changed
- **You choose the address.** If you saved a home-network address next to the main one, pick which one PaperCtrl uses under **You → Servers and accounts → Address in use**, or tap the address on the **You** page. PaperCtrl stays on the address you pick until you change it, also when your Wi-Fi, mobile data or VPN changes.
- **After updating, PaperCtrl uses your main address.** Your home-network address is still saved; if you want to use it at home, pick it under **Address in use**.
- **New servers start on the main address.** The home-network address you add while signing in is checked once and saved, and you switch to it yourself.
- **"Can't reach the server" offers the other address.** When the Documents or Inbox tab can't reach Paperless (or is showing what was loaded last time) and the server has a second address, a bar says which address failed with a **Use home address** or **Use main address** button. Nothing changes until you tap it.
- **Servers and accounts** now says for each server with two addresses which one is in use, and the address row on the **You** page says "tap to change".
- **README** brought up to date: the feature list covers adding photos from the gallery, setting details and reading ASN labels before uploading, the offline document list, saved views and the trash in Organise, two-factor sign-in, the home-network address and the privacy features; there's a **Getting started** section, the usage stats section says scanner uploads are counted too, and a paragraph lists everything PaperCtrl connects to besides your server.

### Removed
- **Automatic address switching.** PaperCtrl no longer checks in the background whether the home-network address answers, and no longer watches for network changes to move between addresses.

### Privacy
- **Google-free.** PaperCtrl no longer asks Google Play services for an emoji font when it starts; emoji use your phone's own font. PaperCtrl uses no Google Play services, Firebase or Google servers.
- **Your token only goes to the address you picked.** Because PaperCtrl no longer tries the home-network address by itself, it never sends anything to that address unless you chose it.

## 0.2.0

The full app: everything PaperCtrl was planned to do is in this version.

### New
- **Document scanner.** The Scan tab opens the camera. PaperCtrl outlines the page live, straightens it and crops it. With **auto-capture** on, it takes the picture by itself once the page holds still; or tap the shutter. There's a flashlight button, and **Add from gallery** imports photos you already took.
- **Multi-page scans.** Keep scanning to add pages, then review them all in a grid. Long-press and drag a page to change the order. Tap a page to move its corners, rotate it, let PaperCtrl find the edges again, use the full photo, retake it or delete it.
- **Four filters:** Original, Enhanced, Greyscale and Black & white. **Use for all pages** applies one to the whole scan, and PaperCtrl remembers the last filter you used for the next scan.
- **PDF quality setting** (Compact 150 dpi, Standard 200 dpi, High 300 dpi) in **Settings → Scanning**.
- **Unfinished scans are kept.** If you leave the scanner, the Scan tab shows how many pages are waiting and lets you continue or discard them.
- **Upload with details.** Before a scan uploads you can set title, correspondent, document type, storage path, tags and the archive serial number (ASN). **Scan ASN label** reads a barcode or QR code with the camera; you can also take the next free ASN from your server. Scans go through the same upload queue as shared files.
- **Documents tab.** Your whole library as a list or a grid with thumbnails, loading more as you scroll. Search titles and text, titles only, full text (with highlighted matches and suggestions as you type) or ASN. Sort by created, added, title, correspondent, ASN or relevance.
- **Filters:** tags (any, all, or without), correspondent, document type, storage path, owner, custom fields, created and added dates, and "only in the inbox".
- **Saved views.** Your Paperless saved views appear as chips above the list, the ones shown on the dashboard or sidebar first. Tap one to see its documents.
- **Bulk actions.** Long-press a document to select several, then add or remove tags, set correspondent, document type or storage path, download them as a ZIP, rotate them, merge them into one new document, or delete them.
- **Offline list.** The first page of your documents and inbox is kept on the phone, so you still see something (with an "Offline" banner) when the server can't be reached.
- **Document screen** with five tabs:
  - **Preview:** the PDF with pinch to zoom and page thumbnails; switch between the searchable PDF and the original file. Files PaperCtrl can't show open in another app.
  - **Details:** edit title, created date, correspondent, document type, storage path, tags and ASN, plus custom fields of every type (text, long text, link, date, yes/no, whole number, number, money, choice and linked documents).
  - **Text:** the text Paperless read from the document, with find-in-text and match count.
  - **Notes:** read, add and delete notes.
  - **History:** what changed and who changed it (when the audit log is on in Paperless).
- **Document actions:** save to Downloads (Downloads/PaperCtrl), share the file, create share links with an expiry (1, 7, 30, 365 days or never) and revoke them, open in the browser, **More like this**, reprocess, change owner and who can view or edit, and delete (with how long it stays in the trash).
- **Inbox tab.** Every document with an inbox tag. **Swipe right** to mark it done (removes the inbox tags; **Undo** in the message puts them back). **Swipe left** for a quick edit sheet with Paperless' own suggestions as chips, and **Save and mark done**. Select several for bulk actions.
- **Organise tab.** Tags, correspondents, document types, storage paths, custom fields and saved views, each with how many documents use it. Add, edit (name, colour, inbox tag, automatic matching, path template, field type and choices) and delete them. Tap one to see its documents.
- **Trash.** Restore deleted documents or empty the trash, from the Organise tab.
- **Notifications:**
  - **Document added** and **Upload failed** notifications can each be turned off in **Settings → Notifications**. "Document added" now opens the document.
  - **Daily inbox reminder** around 9:00 when documents are waiting (off by default).
  - **Push from Paperless through ntfy.** For documents Paperless gets by email or from the consume folder: PaperCtrl registers with the ntfy app (or any UnifiedPush app) and shows a push address plus step-by-step instructions and the webhook body for a Paperless workflow. No Google services involved; see the README.
- **Home screen widget** with a Scan button and how many documents wait in the inbox.
- **Quick Settings tile** "Scan to Paperless".
- **App shortcuts:** long-press the PaperCtrl icon for Scan, Inbox and Search.
- **App lock** (Settings → Privacy): unlock with your fingerprint, face or screen lock when opening PaperCtrl, and again after a minute in the background.
- **Block screenshots** (Settings → Privacy): keeps documents out of screenshots and screen recordings.

### Changed
- The Scan tab now starts the camera scanner; **Upload files** is still there for PDFs and photos on the phone.
- Downloaded and shared document files are kept in the app's private cache and deleted when PaperCtrl starts again or when you remove the server.
- Removing a server also deletes its offline document list.

## 0.1.3

### Security
- **Removing a server now removes everything queued for it.** Before, documents still waiting to upload to a server you removed stayed on the phone (as "failed") with their file names and details. Now, removing a server deletes its waiting uploads, their files and their notifications straight away, and anything left over from a server removed with an earlier version is deleted the next time PaperCtrl starts.
- **Share to PaperCtrl only accepts files from other apps.** A share that points at PaperCtrl's own files (through a `file://` link or one of PaperCtrl's own components) is ignored, so no app can get PaperCtrl to upload your other queued documents or its settings to your server.
- **Size limits for shared files.** Files larger than 1 GB, more than 100 files in one share, or a file that would nearly fill your phone's storage are left out instead of being copied, and PaperCtrl tells you how many were left out.
- **Unfinished shares are deleted sooner.** If PaperCtrl was closed or stopped while you were looking at the share screen, the copies of the shared files are now deleted the next time the app starts, instead of after a day.
- **No file names on the lock screen.** Upload notifications ("Sending…", "Document added", "Upload failed") are marked private: when your phone hides sensitive notification content on the lock screen, they show only their title, never a file name, document title or Paperless' message.
- **Hidden from the recent-apps preview everywhere.** Before, only the sign-in screen was hidden, and leaving it showed the app again. Now the whole app and the share screen show a blank preview in recent apps, so document titles and file names in the queue don't show there.
- **Your home-network address is checked before it gets your token.** PaperCtrl only switches to the home-network address when Paperless itself answers there, not any device that happens to use that address on another network (a café's router, a hotel printer), so your token isn't sent to it.
- **Warning for an unencrypted home-network address.** Typing an `http://` home-network address now shows the same "Not encrypted (HTTP)" warning as the main address, and **You → Servers and accounts** marks a server whose home address isn't encrypted.
- **Plain HTTP can't be redirected to another server.** A server you allowed over HTTP can no longer pass a request on to a different address over HTTP; each hop must be an address you chose.
- **Usage stats stop at once when switched off.** Turning usage stats off now also throws away anything that was still waiting to be sent, so nothing from before can go out if you switch them on again later.
- **No document images saved to storage.** Images PaperCtrl loads (such as document thumbnails in coming updates) are kept in memory only, never written to the phone's storage.

### Changed
- When you remove a server, the confirmation now says that anything still waiting in its upload queue is deleted too.
- The "Nothing to upload" message now mentions that files over 1 GB can't be shared to PaperCtrl.
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) (Bambu Lab printers through Bambuddy, and Spoolman spools), [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) (manage your Proxmox VE server) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates. No change to the app itself.

## 0.1.2

### New
- **Optional anonymous usage stats.** After you connect to your server, PaperCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **You → Settings → Usage stats**. The setting shows exactly what's shared.
- **What's shared:** which screens you open (for example "Inbox", "Scan", "Queue" or "Settings"), and for each upload whether it came from sharing or from **Upload files**, roughly how many pages it has (1, 2–5 or 6+) and what kind of file it is (PDF, image, combined images, text or other). Also the app version, Android version, phone model, language, phone or tablet, and which theme you use.
- **What's never shared:** your server address, username, password or token, and nothing about your documents: no titles, contents, tags, correspondents, document types, file names, search text or document IDs. There's no ID that follows you between sessions either: each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked.
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Builds you make from source can't send stats at all, and the setting doesn't appear in them.

## 0.1.1

### Fixed
- **Connecting to Paperless-ngx 3 failed** with "There's no Paperless-ngx API at this address", even with the right address. Paperless 3 sends visitors of `/api/` on to its API documentation page, and PaperCtrl mistook that page for something other than Paperless. The connection check now asks an API endpoint that always answers directly, so servers behind a reverse proxy such as Nginx Proxy Manager connect normally.

### Changed
- Clearer connection errors: if the address forwards to a sign-in page of your reverse proxy (Authelia, Authentik…) instead of to Paperless, PaperCtrl says so and names where it was sent. When something other than Paperless answers, the message now shows what answered (status, content type, and Cloudflare if it's in between).
- A redirect from your proxy to HTTPS on the same address is followed automatically, and the HTTPS address is saved.

## 0.1.0

### New
- **Share to PaperCtrl:** share PDFs, photos, text and other files Paperless accepts (office documents need Tika on the server) from any app, one or many at once. PaperCtrl copies them straight away, so the sharing app can be closed.
- **Upload files from the Scan tab:** pick documents from your phone with the new **Upload files** button until the camera scanner arrives.
- **Combine images into one PDF:** when you share several images, they're merged into a single PDF in the order you shared them (on by default; turn it off to upload each image separately). Pages get their real paper size and stay small: a full-page photo is a few hundred KB.
- **Optional details before uploading:** title, date, correspondent, document type, tags, storage path and archive serial number (with a **Next free** button that asks the server for the next unused ASN). Pickers list what's on your server and are searchable. Leave the details folded away and tap **Quick upload** to let Paperless match everything itself.
- **Upload queue that works offline:** every upload waits in a queue that survives closing the app and restarting the phone, and goes out by itself once your server is reachable. If you have several servers, you choose which one each share goes to.
- **Queue screen** (Scan tab, or tap a notification) showing each document as waiting, uploading with progress, being processed by Paperless, added, or failed with Paperless' own reason (for example "It is a duplicate of document #12"). Retry, edit the details of anything not sent yet, open an added document in Paperless, or remove items.
- **Notifications:** a progress notification while documents upload and Paperless processes them, then "Document added" with its title, or "Upload failed" with the reason. PaperCtrl asks for notification permission the first time you share something.
- Files are deleted from the phone as soon as Paperless has added them; finished items leave the queue list after a week.
- **Connect to your Paperless-ngx server.** On first start PaperCtrl asks for your server's address, then signs in with your username and password, or with an API token. Use a token if you sign in to Paperless with single sign-on (SSO); the screen explains where to find it in the Paperless web app.
- **Two-factor authentication:** accounts with an authenticator app can sign in by entering the current code. PaperCtrl asks for it automatically when the server needs one.
- **Your password is never saved.** It's used once to get an API token from the server, and only the token is kept, encrypted with a key that never leaves this phone.
- **Self-signed certificates:** when your server's certificate isn't trusted by Android, PaperCtrl shows who it was issued to, its validity and its SHA-256 fingerprint, and only trusts that exact certificate once you confirm it. If the certificate later changes, PaperCtrl refuses to connect instead of quietly accepting it; adding the server again shows the new certificate with a warning.
- **Home-network address:** optionally add a second address (for example the server's LAN IP). PaperCtrl uses it whenever it answers and the main address everywhere else, and switches by itself when you join or leave Wi-Fi or a VPN. The You page shows which one is in use.
- **Several servers and accounts:** add more from You → Servers and accounts, switch between them with a tap, or remove one from the phone.
- **Clear connection errors:** separate explanations for an unreachable server, a rejected certificate, a wrong password or code, an address with no Paperless API (with a hint about sub-paths), and a Paperless version too old for the app.
- **You page** now shows your name, whether you're an administrator, the Paperless version and the server address in use.

### Security
- An address typed without `https://` is tried over HTTPS only; plain HTTP needs your explicit confirmation, and an HTTPS connection can never be redirected to HTTP.
- Requests that carry your password are never passed on to another server by a redirect, and your token is removed from any redirect that leaves the server.
- The sign-in screen is hidden from the recent-apps preview, since it can show your password or token.

## 0.0.1

The first PaperCtrl build: the foundation for the scanner and document browser that arrive in the next updates. It doesn't connect to a Paperless-ngx server yet.

### New
- **Four tabs** in a floating glass tab bar: Inbox, Documents, Scan and Organise. Each one explains what it will do; the features themselves come in the following updates. On tablets and unfolded foldables the tabs move to a side rail.
- **You page**, opened by tapping the profile picture in the top corner of any tab, with Settings, a link to support development on GitHub Sponsors, the source code and the bug tracker.
- **Appearance settings:** follow the system theme, or pick dark, light or pure black, and optionally use your wallpaper's colours.
- **App icon** in the Ctrl series keycap style, with a themed (monochrome) version for Android's themed icons.

### Security
- Nothing from the app is included in Android cloud backups or device-to-device transfers, so the server logins coming in later updates stay on this phone.
