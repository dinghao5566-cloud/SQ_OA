package com.chat.uikit.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

import android.os.Environment;

public class FileUtils {
    private String SDPATH;
    //构造函数
    public  FileUtils()
    {
        //得到当前外部存储设备的目录
        SDPATH = Environment.getExternalStorageDirectory()+ "/";   //getPath方法看可以不要不
    }
    //返回SD卡目录
    public String getSDPATH()
    {
        return SDPATH;
    }
    //在SD卡上创建文件
    public File createSDFile(String filename) throws IOException
    {
        File file = new File(SDPATH +filename);
        file.createNewFile();
        return file;
    }
    //在SD卡上创建目录
    public File createSDDir(String dirName)
    {
        File dir = new File(SDPATH + dirName);
        dir.mkdir();
        return dir;
    }
    //判断SD卡上文件是否存在
    public boolean isFileExist(String filename)
    {
        File file = new File(SDPATH + filename);
        return file.exists();
    }
    //将一个InputStream里的数据写入SD卡中
    public File write2SDFromInput(String path,String filename,InputStream input)
    {
        OutputStream output = null;
        File file =null;
        try
        {
            createSDDir(path);
            file = createSDFile(path + filename);
            output = new  FileOutputStream(file);//构造FileOutputStream用于给文件中写入内容
            byte buffer[] = new byte[4*1024];
            while(input.read(buffer) !=-1)
            {
                output.write(buffer);
            }
            output.flush();
        }catch(Exception ex)
        {
            ex.printStackTrace();
        }
        finally
        {
            try
            {
                output.close();
            }catch(Exception e)
            {
                e.printStackTrace();
            }
        }
        return file;
    }
}