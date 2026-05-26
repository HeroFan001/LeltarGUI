public class leltar {
    public String megnevezes;
    public int ev;
    public int darab;
    public int egysegAr;

    public leltar(String sor) {
        String[] tomb = sor.split(";");
        megnevezes = tomb[0].trim();
        ev = Integer.parseInt(tomb[1].trim());
        darab = Integer.parseInt(tomb[2].trim());
        egysegAr = Integer.parseInt(tomb[3].trim());
    }

    public int osszErtek() { return darab * egysegAr; }
}
