//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import java.io.*;

public class MCH_InputFile
{
    public File file;
    public BufferedReader br;
    
    public MCH_InputFile() {
        this.file = null;
        this.br = null;
    }
    
    public boolean open(final String path) {
        this.close();
        this.file = new File(path);
        final String filePath = this.file.getAbsolutePath();
        try {
            // MCH_Assets reads from the unpacked folder, from inside the mod jar
            // or from the classpath, so this works for a normal installation.
            this.br = new BufferedReader(new InputStreamReader(MCH_Assets.openStream(path)));
        }
        catch (Exception e) {
            MCH_Lib.DbgLog(true, "FILE open failed MCH_InputFile.open:" + filePath, new Object[0]);
            return false;
        }
        return true;
    }
    
    public boolean openUTF8(final File file) {
        return this.openUTF8(file.getPath());
    }
    
    public boolean openUTF8(final String path) {
        this.close();
        this.file = new File(path);
        try {
            this.br = new BufferedReader(new InputStreamReader(MCH_Assets.openStream(path), "UTF-8"));
        }
        catch (Exception e) {
            // A missing resource is a normal situation for an optional file;
            // spamming a stack trace for it only hides real errors.
            MCH_Lib.DbgLog(true, "FILE open failed MCH_InputFile.openUTF8:" + path, new Object[0]);
            return false;
        }
        return true;
    }
    
    public String readLine() {
        try {
            return (this.br != null) ? this.br.readLine() : null;
        }
        catch (IOException e) {
            return null;
        }
    }
    
    public void close() {
        try {
            if (this.br != null) {
                this.br.close();
            }
        }
        catch (IOException ex) {}
        this.br = null;
    }
}
