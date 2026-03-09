package model;

public class BookDTO {

    public long    id;
    public String  title;
    public String  author;
    public int     year;
    public boolean borrowed;

    public BookDTO() {}


    public long    getId()       { return id;       }
    public String  getTitle()    { return title;    }
    public String  getAuthor()   { return author;   }
    public int     getYear()     { return year;     }
    public boolean isBorrowed()  { return borrowed; }

    @Override
    public String toString() {
        return "BookDTO{id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", year=" + year +
                ", borrowed=" + borrowed + '}';
    }
}
