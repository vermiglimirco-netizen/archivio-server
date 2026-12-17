package it.server;

    public class EsitoValidazione 
    {
        final String nomeFile;
        final int codiceErrore;
        final String fraseErrore;
        final String messaggioErrore;

        EsitoValidazione(String nomeFile) 
        {
            this.nomeFile = nomeFile;
            this.codiceErrore = 200;
            this.fraseErrore = "OK";
            this.messaggioErrore = null;
        }

        EsitoValidazione(int codiceErrore, String fraseErrore, String messaggioErrore) 
        {
            this.nomeFile = null;
            this.codiceErrore = codiceErrore;
            this.fraseErrore = fraseErrore;
            this.messaggioErrore = messaggioErrore;
        }
}
