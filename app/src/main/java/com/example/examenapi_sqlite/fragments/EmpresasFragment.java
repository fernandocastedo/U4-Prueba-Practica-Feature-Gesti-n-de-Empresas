package com.example.examenapi_sqlite.fragments;

import static android.os.Build.VERSION_CODES_FULL.R;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenapi_sqlite.R;
import com.example.examenapi_sqlite.adapters.EmpresaAdapter;
import com.example.examenapi_sqlite.models.Empresa;
import com.example.examenapi_sqlite.repositories.EmpresaRepository;
import com.example.examenapi_sqlite.utils.NetworkUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class EmpresasFragment extends Fragment {
    
    private RecyclerView recyclerView;
    private TextView txtEmpty;
    private TextInputEditText editSearch;
    private EmpresaAdapter adapter;
    private List<Empresa> empresas = new ArrayList<>();
    private EmpresaRepository empresaRepository;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        editSearch = view.findViewById(R.id.editSearch);
        
        empresaRepository = new EmpresaRepository(getContext());
        
        setupRecyclerView();
        setupSearch();
        loadEmpresas();
        
        return view;
    }
    
    private void setupRecyclerView() {
        adapter = new EmpresaAdapter(empresas, new EmpresaAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Empresa empresa) {
                showEmpresaDetails(empresa);
            }
            
            @Override
            public void onEditClick(Empresa empresa) {
                showEmpresaDialog(empresa);
            }
            
            @Override
            public void onDeleteClick(Empresa empresa) {
                deleteEmpresa(empresa);
            }
        });
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }
    
    private void setupSearch() {
        editSearch.setOnEditorActionListener((v, actionId, event) -> {
            String search = editSearch.getText().toString().trim();
            loadEmpresas(search.isEmpty() ? null : search);
            return true;
        });
    }
    
    private void loadEmpresas() {
        loadEmpresas(null);
    }
    
    private void loadEmpresas(String search) {
        showProgress(true);
        
        empresaRepository.getEmpresas(search, new EmpresaRepository.DataCallback<List<Empresa>>() {
            @Override
            public void onSuccess(List<Empresa> data) {
                showProgress(false);
                empresas = data;
                adapter.updateEmpresas(empresas);
                txtEmpty.setVisibility(empresas.isEmpty() ? View.VISIBLE : View.GONE);
                
                // Mostrar indicador de modo offline si es necesario
                if (!NetworkUtils.isOnline(getContext())) {
                    Toast.makeText(getContext(), "Modo offline: Mostrando datos locales", 
                            Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    public void showEmpresaDialog(@Nullable Empresa empresa) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_form_empresa, null);
        
        EditText editNit = dialogView.findViewById(R.id.editNit);
        EditText editNombre = dialogView.findViewById(R.id.editNombre);
        EditText editApellido = dialogView.findViewById(R.id.editApellido);
        EditText editTelefono = dialogView.findViewById(R.id.editTelefono);
        EditText editEmail = dialogView.findViewById(R.id.editEmail);
        EditText editDireccion = dialogView.findViewById(R.id.editDireccion);
        
        boolean isEdit = empresa != null;
        
        if (isEdit) {
            editNombre.setText(empresa.getNombre());
            editTelefono.setText(empresa.getTelefono());
            editApellido.setText(empresa.Observaciones());
            editEmail.setText(empresa.getEmail());
            editDireccion.setText(empresa.getDireccion());
        }
        
        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle(isEdit ? "Editar Empresa" : "Nuevo Empresa")
                .setView(dialogView)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null)
                .create();
        
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (validateAndSave(editNit, editNombre, editApellido, editTelefono, 
                        editEmail, editDireccion, empresa, dialog)) {
                    dialog.dismiss();
                }
            });
        });
        
        dialog.show();
    }
    
    private boolean validateAndSave(EditText editNit, EditText editNombre, EditText editApellido,
                                   EditText editTelefono, EditText editEmail, EditText editDireccion,
                                   Empresa empresa, AlertDialog dialog) {
        if (TextUtils.isEmpty(editNombre.getText())) {
            editNombre.setError("Nombre requerido");
            return false;
        }
        if (TextUtils.isEmpty(editApellido.getText())) {
            editApellido.setError("Apellido requerido");
            return false;
        }
        
        Empresa c = empresa != null ? empresa : new Empresa();
        c.setNit(editNit.getText().toString().trim());
        c.setNombre(editNombre.getText().toString());
        c.setApellido(editApellido.getText().toString());
        c.setTelefono(editTelefono.getText().toString().trim());
        c.setEmail(editEmail.getText().toString().trim());
        c.setDireccion(editDireccion.getText().toString().trim());
        
        if (empresa != null) {
            updateEmpresa(c);
        } else {
            createEmpresa(c);
        }
        
        return true;
    }
    
    private void createEmpresa(Empresa empresa) {
        showProgress(true);
        empresaRepository.createEmpresa(empresa, new EmpresaRepository.DataCallback<Empresa>() {
            @Override
            public void onSuccess(Empresa data) {
                showProgress(false);
                String mode = NetworkUtils.isOnline(getContext()) ? "Online" : "Offline (se sincronizará después)";
                Toast.makeText(getContext(), "Empresa creado exitosamente (" + mode + ")", 
                        Toast.LENGTH_SHORT).show();
                loadEmpresas();
            }
            
            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void updateEmpresa(Empresa empresa) {
        showProgress(true);
        empresaRepository.updateEmpresa(empresa, new EmpresaRepository.DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                showProgress(false);
                String mode = NetworkUtils.isOnline(getContext()) ? "Online" : "Offline (se sincronizará después)";
                Toast.makeText(getContext(), "Empresa actualizado exitosamente (" + mode + ")", 
                        Toast.LENGTH_SHORT).show();
                loadEmpresas();
            }
            
            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void deleteEmpresa(Empresa empresa) {
        new AlertDialog.Builder(getContext())
                .setTitle("Eliminar Empresa")
                .setMessage("¿Está seguro de eliminar " + empresa.getNombreCompleto() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    showProgress(true);
                    empresaRepository.deleteEmpresa(empresa.getId(), new EmpresaRepository.DataCallback<Void>() {
                        @Override
                        public void onSuccess(Void data) {
                            showProgress(false);
                            String mode = NetworkUtils.isOnline(getContext()) ? "Online" : "Offline";
                            Toast.makeText(getContext(), "Empresa eliminado (" + mode + ")", 
                                    Toast.LENGTH_SHORT).show();
                            loadEmpresas();
                        }
                        
                        @Override
                        public void onError(String error) {
                            showProgress(false);
                            Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void showEmpresaDetails(Empresa empresa) {
        String details = "NIT: " + (empresa.getNit() != null ? empresa.getNit() : "N/A") + "\n" +
                "Nombre: " + empresa.getNombre() + "\n" +
                "Apellido: " + empresa.getApellido() + "\n" +
                "Teléfono: " + (empresa.getTelefono() != null ? empresa.getTelefono() : "N/A") + "\n" +
                "Email: " + (empresa.getEmail() != null ? empresa.getEmail() : "N/A") + "\n" +
                "Dirección: " + (empresa.getDireccion() != null ? empresa.getDireccion() : "N/A") + "\n" +
                "Total Compras: " + empresa.getTotalCompras() + "\n" +
                "Total Gastado: Q" + empresa.getTotalGastado();
        
        new AlertDialog.Builder(getContext())
                .setTitle("Detalles del Empresa")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
    
    private void showProgress(boolean show) {
        if (getActivity() != null) {
            View progressIndicator = getActivity().findViewById(R.id.progressIndicator);
            if (progressIndicator != null) {
                progressIndicator.setVisibility(show ? View.VISIBLE : View.GONE);
            }
        }
    }
}

