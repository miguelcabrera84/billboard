package com.example.billboard;

public class Cancion {
    private String songId;
    private String performer;
    private String song;
    private String spotifyGenre;
    private String spotifyTrackId;
    private String spotifyTrackPreviewUrl;
    private double spotifyTrackDurationMs;
    private Boolean spotifyTrackExplicit;
    private String spotifyTrackAlbum;
    private double danceability;
    private double energy;
    private double key;
    private double loudness;
    private double mode;
    private double speechiness;
    private double acousticness;
    private double instrumentalness;
    private double liveness;
    private double valence;
    private double tempo;
    private double timeSignature;
    private double popularity;
    private double peakPosition;
    private double weeksOnChart;
    private String firstWeek;
    private String lastWeek;
    private String chartSuccessTier;
    private String hitLongevityProfile;
    private String acousticMoodCluster;
    private String musicalEra;
    private String evidenceSpan;
    private String cotRationale;
    private double confidenceScore;

    public Cancion(String songId, String performer, String song, String spotifyGenre,
                   String spotifyTrackId, String spotifyTrackPreviewUrl,
                   double spotifyTrackDurationMs, Boolean spotifyTrackExplicit,
                   String spotifyTrackAlbum, double danceability, double energy,
                   double key, double loudness, double mode, double speechiness,
                   double acousticness, double instrumentalness, double liveness,
                   double valence, double tempo, double timeSignature, double popularity,
                   double peakPosition, double weeksOnChart, String firstWeek,
                   String lastWeek, String chartSuccessTier, String hitLongevityProfile,
                   String acousticMoodCluster, String musicalEra, String evidenceSpan,
                   String cotRationale, double confidenceScore) {
        this.songId = songId;
        this.performer = performer;
        this.song = song;
        this.spotifyGenre = spotifyGenre;
        this.spotifyTrackId = spotifyTrackId;
        this.spotifyTrackPreviewUrl = spotifyTrackPreviewUrl;
        this.spotifyTrackDurationMs = spotifyTrackDurationMs;
        this.spotifyTrackExplicit = spotifyTrackExplicit;
        this.spotifyTrackAlbum = spotifyTrackAlbum;
        this.danceability = danceability;
        this.energy = energy;
        this.key = key;
        this.loudness = loudness;
        this.mode = mode;
        this.speechiness = speechiness;
        this.acousticness = acousticness;
        this.instrumentalness = instrumentalness;
        this.liveness = liveness;
        this.valence = valence;
        this.tempo = tempo;
        this.timeSignature = timeSignature;
        this.popularity = popularity;
        this.peakPosition = peakPosition;
        this.weeksOnChart = weeksOnChart;
        this.firstWeek = firstWeek;
        this.lastWeek = lastWeek;
        this.chartSuccessTier = chartSuccessTier;
        this.hitLongevityProfile = hitLongevityProfile;
        this.acousticMoodCluster = acousticMoodCluster;
        this.musicalEra = musicalEra;
        this.evidenceSpan = evidenceSpan;
        this.cotRationale = cotRationale;
        this.confidenceScore = confidenceScore;
    }

    public String getSongId() { return songId; }
    public String getPerformer() { return performer; }
    public String getSong() { return song; }
    public String getSpotifyGenre() { return spotifyGenre; }
    public String getSpotifyTrackId() { return spotifyTrackId; }
    public String getSpotifyTrackPreviewUrl() { return spotifyTrackPreviewUrl; }
    public double getSpotifyTrackDurationMs() { return spotifyTrackDurationMs; }
    public Boolean getSpotifyTrackExplicit() { return spotifyTrackExplicit; }
    public String getSpotifyTrackAlbum() { return spotifyTrackAlbum; }
    public double getDanceability() { return danceability; }
    public double getEnergy() { return energy; }
    public double getKey() { return key; }
    public double getLoudness() { return loudness; }
    public double getMode() { return mode; }
    public double getSpeechiness() { return speechiness; }
    public double getAcousticness() { return acousticness; }
    public double getInstrumentalness() { return instrumentalness; }
    public double getLiveness() { return liveness; }
    public double getValence() { return valence; }
    public double getTempo() { return tempo; }
    public double getTimeSignature() { return timeSignature; }
    public double getPopularity() { return popularity; }
    public double getPeakPosition() { return peakPosition; }
    public double getWeeksOnChart() { return weeksOnChart; }
    public String getFirstWeek() { return firstWeek; }
    public String getLastWeek() { return lastWeek; }
    public String getChartSuccessTier() { return chartSuccessTier; }
    public String getHitLongevityProfile() { return hitLongevityProfile; }
    public String getAcousticMoodCluster() { return acousticMoodCluster; }
    public String getMusicalEra() { return musicalEra; }
    public String getEvidenceSpan() { return evidenceSpan; }
    public String getCotRationale() { return cotRationale; }
    public double getConfidenceScore() { return confidenceScore; }
}
