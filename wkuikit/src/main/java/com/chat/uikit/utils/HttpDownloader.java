package com.chat.uikit.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

import android.app.backup.FileBackupHelper;

public class HttpDownloader {
    URL url = null;
    //下载文档文件
    public String download(String urlstr)
    {
        StringBuffer sb = new StringBuffer();
        String line = null;
        BufferedReader buffer = null;
        try {
            url = new URL(urlstr);
            HttpURLConnection httpConn = (HttpURLConnection)url.openConnection();
            buffer= new BufferedReader(new InputStreamReader(httpConn.getInputStream()));//IO包的封装
            while((line=buffer.readLine())!=null)
            {
                sb.append(line);
            }
        } catch (Exception e) {

            e.printStackTrace();
        }
        finally
        {
            try {
                buffer.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return sb.toString();
    }

    //返回-1：表示下载文件出错；返回0：表示下载成功；返回1：表示文件已经存在
    public int downfile(String urlstr,String path,String filename)
    {
        InputStream input = null;
        try {
            FileUtils fileUtils = new FileUtils();
            if(fileUtils.isFileExist(path + filename))
            {
                return 1;
            }
            else
            {
                input = getInputStreamFromUrl(urlstr);
                File resultFile = fileUtils.write2SDFromInput(path, filename, input);
                if(resultFile == null)
                {
                    return -1;
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }

        return 0;
    }

    public InputStream getInputStreamFromUrl(String urlstr) throws IOException
    {
        url = new URL(urlstr);
        HttpURLConnection httpConn = (HttpURLConnection)url.openConnection();
        InputStream input = httpConn.getInputStream();
        return input;
    }
}