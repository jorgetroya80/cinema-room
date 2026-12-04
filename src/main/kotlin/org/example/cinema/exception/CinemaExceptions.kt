package org.example.cinema.exception

class SeatAlreadyPurchasedException :
    RuntimeException("The ticket has been already purchased!")

class SeatOutOfBoundsException :
    RuntimeException("The number of a row or a column is out of bounds!")

class WrongTokenException :
    RuntimeException("Wrong token!")

class WrongPasswordException :
    RuntimeException("The password is wrong!")
