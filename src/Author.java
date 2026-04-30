package org.example;

public class Author {
    private int authorID;
    private String firstName;
    private String lastName;

    public Author(int authorID, String firstName, String lastName) {
        this.authorID = authorID;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public int getAuthorID() { return authorID; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
}
