Author - Corin Yelland @ corin.yelland@gmail.com

This is my first android app project that uses jetpack compose and libraries like retrofit. 
It's a general movie app where you can discover new movies, save them and review them. 
There is a tinder swipe feature which lets you swipe through movies and adds them to your watch list.
The backend code is included, which is optional to the functionality of the app.
The backend just recommends movies during the movie swiping part and the "For you" section on the home page appears when its live.

To get the app running, you will need to enable usb debugging on your android phone, then get an API key from the TMDB website.
Go into app/ kotlin + java/ yorin.celland.what2watch/ network/ MovieAPI.kt
Go to line 16 and change the api key to the one you generated.
If you are running on the emulator, change the baseServer url in the same file to 10.0.2.2:5000
If not then just change the IP to your machines IP

The main.py file is the only thing that needs to be run for the backend to work, it will take a while to match keys but
should be working after that

Improvements:
This is only really configured for the S23 phone, it could be improved by making buttons and stuff fit no matter the screen size
Dependency injection is used, but only for the movie database. The movie api should also be injected but i didn't to save some time and because nearly every screen needed it
Alot of the view model functions are essentially the same just repeated, that could be made to be cleaner
There are also no unit tests

