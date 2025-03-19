CS313_DISORD


**Overview**

The server consists of 5 chatrooms.
When a client joins the server they are automatically entered into chatroom 1.
Whenever a client changes chatroom the history for that chatroom (last 100 messages) is printed from server
If a client joins with the same name currently that will mean the other client with the same name will not recieve anymore messages.
No input validation has been completed yet so some commands like @ and //-> may cause program to crash if entered incorrectly, 
or if used improperly e.g. private message to client that does not exist.

**Possible commands**

//->X (changes the user to chatroom X, 1 <= x <= 5)
@X message (sends message to user X)
@color : X (changes color to X for all users) - Still in development
@sendFile : targetUser : filepath : filetype (initiates request to the server) (filetype can be image, video or livevideo)
@recieveFile : targetUser : filepath (if its a live video just put filepath "NA")

exit



**Concurrency issues**

1) Chatroom arrays containing client names
    -Concurrency issue is concurrent modification & iteration, solved by using a ReEntrantReadWriteLock
2) History arrays containing history for each chatroom
    -Concurrnecy issue is also concurrent modification & iteration, solved by using synchronized statements in messageHistory Class
3) TODO: Color changes
    -Concurrency issue is color changes not reaching all clients in same order causing differences.
