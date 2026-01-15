USE KayipEsyaDB;
GO

IF OBJECT_ID('Mesajlar', 'U') IS NOT NULL DROP TABLE Mesajlar;
IF OBJECT_ID('Ilanlar', 'U') IS NOT NULL DROP TABLE Ilanlar;
IF OBJECT_ID('Kullanicilar', 'U') IS NOT NULL DROP TABLE Kullanicilar;
GO


CREATE TABLE Kullanicilar (
    id INT IDENTITY(1,1) PRIMARY KEY,
    tc_no VARCHAR(11) NOT NULL UNIQUE,
    kimlik_seri_no VARCHAR(10) NOT NULL,
    ad VARCHAR(50),
    soyad VARCHAR(50),
    telefon VARCHAR(15),
    eposta VARCHAR(100),
    sifre VARCHAR(50) NOT NULL,
    rol VARCHAR(20) DEFAULT 'user' 
);
GO
    
CREATE TABLE Ilanlar (
    id INT IDENTITY(1,1) PRIMARY KEY,
    kullanici_id INT,
    sehir VARCHAR(50),
    bolge VARCHAR(50),
    esya_adi VARCHAR(100),      
    aciklama VARCHAR(MAX),
    kategori NVARCHAR(20) DEFAULT 'ESYA', 
    alt_baslik NVARCHAR(50) DEFAULT '',  
    tarih DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(id)
);
GO

CREATE TABLE Mesajlar (
    id INT IDENTITY(1,1) PRIMARY KEY,
    gonderen_id INT,
    alici_id INT,
    ilan_id INT, 
    mesaj NVARCHAR(MAX),
    tarih DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (gonderen_id) REFERENCES Kullanicilar(id),
    FOREIGN KEY (alici_id) REFERENCES Kullanicilar(id),
    FOREIGN KEY (ilan_id) REFERENCES Ilanlar(id)
);
GO

INSERT INTO Kullanicilar (tc_no, kimlik_seri_no, ad, soyad, telefon, eposta, sifre, rol)
VALUES ('00000000000', '0000', 'Sistem', 'Yoneticisi', '05000000000', 'admin@sistem.com', 'admin123', 'admin');
GO